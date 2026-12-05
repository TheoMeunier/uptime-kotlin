package fr.tmenier.core.probes.checks.sftp

import com.jcraft.jsch.ChannelSftp
import com.jcraft.jsch.HostKey
import com.jcraft.jsch.HostKeyRepository
import com.jcraft.jsch.JSch
import com.jcraft.jsch.JSchException
import com.jcraft.jsch.KeyPair
import com.jcraft.jsch.SftpATTRS
import com.jcraft.jsch.SftpException
import com.jcraft.jsch.UIKeyboardInteractive
import com.jcraft.jsch.UserInfo
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.platform.crypto.EncryptionService
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.context.ApplicationScoped
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64

fun interface SftpHealthCheck {
    fun check(
        content: ProbeContent.Sftp,
        timeoutSeconds: Int,
    ): SftpCheckResult
}

@RegisterForReflection
data class SftpCheckResult(
    val hostKeyFingerprint: String,
    val path: SftpPathInfo? = null,
)

@RegisterForReflection
data class SftpPathInfo(
    val path: String,
    val directory: Boolean,
    val size: Long,
    val modifiedAt: Instant?,
)

class SftpCheckException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

@ApplicationScoped
class JschSftpHealthCheck(
    private val encryptionService: EncryptionService,
) : SftpHealthCheck {
    override fun check(
        content: ProbeContent.Sftp,
        timeoutSeconds: Int,
    ): SftpCheckResult {
        val timeoutMilliseconds = timeoutSeconds * 1_000
        val jsch = JSch()
        if (content.authMethod == SftpAuthMethod.PRIVATE_KEY) {
            addIdentity(jsch, content)
        }

        val hostKeys = PinnedHostKeyRepository(content.hostKeyFingerprint)
        val session = jsch.getSession(content.username, content.hostname, content.port)
        session.setHostKeyRepository(hostKeys)
        SESSION_CONFIG.forEach(session::setConfig)
        when (content.authMethod) {
            SftpAuthMethod.PASSWORD -> {
                val password = encryptionService.decryptIfEncrypted(content.password)
                session.setConfig("PreferredAuthentications", "password,keyboard-interactive")
                session.setPassword(password)
                session.userInfo = PasswordUserInfo(password)
            }

            SftpAuthMethod.PRIVATE_KEY -> session.setConfig("PreferredAuthentications", "publickey")
        }
        session.timeout = timeoutMilliseconds

        try {
            session.connect(timeoutMilliseconds)
            val channel = session.openChannel("sftp") as ChannelSftp
            try {
                channel.connect(timeoutMilliseconds)
                val path =
                    content.path
                        ?.takeIf(String::isNotBlank)
                        ?.let { stat(channel, it) }
                        ?: run {
                            channel.pwd()
                            null
                        }
                return SftpCheckResult(hostKeyFingerprint = hostKeys.presented.orEmpty(), path = path)
            } finally {
                channel.disconnect()
            }
        } catch (error: HostKeyMismatchException) {
            throw SftpCheckException(error.message.orEmpty(), error)
        } catch (error: JSchException) {
            throw SftpCheckException(describe(error, content), error)
        } finally {
            session.disconnect()
        }
    }

    private fun addIdentity(
        jsch: JSch,
        content: ProbeContent.Sftp,
    ) {
        val privateKey = normalizePrivateKey(encryptionService.decryptIfEncrypted(content.privateKey))
        val passphrase =
            encryptionService
                .decryptIfEncrypted(content.privateKeyPassphrase)
                .takeIf(String::isNotEmpty)
                ?.toByteArray(Charsets.UTF_8)
        val keyBytes = privateKey.toByteArray(Charsets.UTF_8)
        try {
            if (passphrase == null && KeyPair.load(jsch, keyBytes, null).isEncrypted) {
                throw SftpCheckException("The private key is encrypted: enter its passphrase in the monitor")
            }
            jsch.addIdentity(IDENTITY_NAME, keyBytes, null, passphrase)
        } catch (error: JSchException) {
            val hint = if (passphrase == null) "unsupported format" else "wrong passphrase or unsupported format"
            throw SftpCheckException("Cannot load the private key ($hint): ${error.message}", error)
        }
    }

    private fun stat(
        channel: ChannelSftp,
        path: String,
    ): SftpPathInfo {
        val attributes =
            try {
                channel.stat(path)
            } catch (error: SftpException) {
                val reason =
                    when (error.id) {
                        ChannelSftp.SSH_FX_NO_SUCH_FILE -> "not found"
                        ChannelSftp.SSH_FX_PERMISSION_DENIED -> "permission denied"
                        else -> error.message ?: "error ${error.id}"
                    }
                throw SftpCheckException("Path $path: $reason", error)
            }
        val hasTimes = (attributes.flags and SftpATTRS.SSH_FILEXFER_ATTR_ACMODTIME) != 0
        val modifiedAt = if (hasTimes) Instant.ofEpochSecond(attributes.mTime.toLong() and 0xFFFFFFFFL) else null

        return SftpPathInfo(path = path, directory = attributes.isDir, size = attributes.size, modifiedAt = modifiedAt)
    }

    internal fun describe(
        error: JSchException,
        content: ProbeContent.Sftp,
    ): String {
        val message = error.message.orEmpty()
        if (AUTHENTICATION_FAILURES.any(message::startsWith)) {
            val method = if (content.authMethod == SftpAuthMethod.PRIVATE_KEY) "private key" else "password"
            return "Authentication failed for user ${content.username} ($method)"
        }

        return when (val cause = error.cause) {
            is UnknownHostException -> "Unknown host ${content.hostname}"
            is ConnectException -> "Connection refused by ${content.hostname}:${content.port}"
            is NoRouteToHostException -> "No route to ${content.hostname}"
            is SocketTimeoutException -> "Timed out: ${cause.message ?: "no answer"}"
            null -> message
            else -> cause.message ?: message
        }
    }

    internal fun normalizePrivateKey(privateKey: String): String = privateKey.replace("\r\n", "\n").trim() + "\n"

    private companion object {
        const val IDENTITY_NAME = "uptime-kotlin"
        val AUTHENTICATION_FAILURES = listOf("Auth fail", "Auth cancel", "USERAUTH fail")
    }
}

internal class PinnedHostKeyRepository(
    private val expectedFingerprint: String?,
) : HostKeyRepository {
    var presented: String? = null
        private set

    override fun check(
        host: String,
        key: ByteArray,
    ): Int {
        val fingerprint = fingerprint(key)
        presented = fingerprint
        if (expectedFingerprint != null && fingerprint != expectedFingerprint) {
            throw HostKeyMismatchException(
                "Host key mismatch for $host: the server presented $fingerprint, $expectedFingerprint was expected. " +
                    "Update the monitor if the server key was changed on purpose.",
            )
        }

        return HostKeyRepository.OK
    }

    override fun add(
        hostkey: HostKey,
        ui: UserInfo?,
    ) = Unit

    override fun remove(
        host: String,
        type: String,
    ) = Unit

    override fun remove(
        host: String,
        type: String,
        key: ByteArray,
    ) = Unit

    override fun getKnownHostsRepositoryID(): String = "uptime-kotlin"

    override fun getHostKey(): Array<HostKey> = emptyArray()

    override fun getHostKey(
        host: String,
        type: String?,
    ): Array<HostKey> = emptyArray()

    companion object {
        fun fingerprint(key: ByteArray): String =
            "SHA256:" + Base64.getEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(key))
    }
}

internal class HostKeyMismatchException(
    message: String,
) : RuntimeException(message)

private class PasswordUserInfo(
    private val password: String,
) : UserInfo,
    UIKeyboardInteractive {
    override fun getPassphrase(): String? = null

    override fun getPassword(): String = password

    override fun promptPassword(message: String?): Boolean = true

    override fun promptPassphrase(message: String?): Boolean = false

    override fun promptYesNo(message: String?): Boolean = false

    override fun showMessage(message: String?) = Unit

    override fun promptKeyboardInteractive(
        destination: String?,
        name: String?,
        instruction: String?,
        prompt: Array<String>,
        echo: BooleanArray,
    ): Array<String>? = if (echo.any { it }) null else Array(prompt.size) { password }
}

internal val SESSION_CONFIG: Map<String, String> =
    run {
        val hostKeys = "ssh-ed25519,ecdsa-sha2-nistp256,ecdsa-sha2-nistp384,ecdsa-sha2-nistp521,rsa-sha2-512,rsa-sha2-256"
        val ciphers = "aes128-gcm@openssh.com,aes256-gcm@openssh.com,aes128-ctr,aes192-ctr,aes256-ctr"
        val macs = "hmac-sha2-256-etm@openssh.com,hmac-sha2-512-etm@openssh.com,hmac-sha2-256,hmac-sha2-512"
        mapOf(
            "StrictHostKeyChecking" to "yes",
            "kex" to
                "curve25519-sha256,curve25519-sha256@libssh.org,ecdh-sha2-nistp256,ecdh-sha2-nistp384,ecdh-sha2-nistp521," +
                "diffie-hellman-group-exchange-sha256,diffie-hellman-group16-sha512,diffie-hellman-group18-sha512,diffie-hellman-group14-sha256",
            "server_host_key" to hostKeys,
            "PubkeyAcceptedAlgorithms" to hostKeys,
            "cipher.s2c" to ciphers,
            "cipher.c2s" to ciphers,
            "mac.s2c" to macs,
            "mac.c2s" to macs,
            "CheckKexes" to "curve25519-sha256,curve25519-sha256@libssh.org",
            "CheckSignatures" to "ssh-ed25519",
            "CheckCiphers" to "",
        )
    }

@RegisterForReflection(
    classNames = [
        "com.jcraft.jsch.DH25519",
        "com.jcraft.jsch.DHEC256",
        "com.jcraft.jsch.DHEC384",
        "com.jcraft.jsch.DHEC521",
        "com.jcraft.jsch.DHGEX256",
        "com.jcraft.jsch.DHG14256",
        "com.jcraft.jsch.DHG16",
        "com.jcraft.jsch.DHG18",
        "com.jcraft.jsch.jce.XDH",
        "com.jcraft.jsch.jce.ECDHN",
        "com.jcraft.jsch.jce.DH",
        "com.jcraft.jsch.jce.SHA1",
        "com.jcraft.jsch.jce.SHA256",
        "com.jcraft.jsch.jce.SHA384",
        "com.jcraft.jsch.jce.SHA512",
        "com.jcraft.jsch.jce.MD5",
        "com.jcraft.jsch.jce.SignatureEd25519",
        "com.jcraft.jsch.jce.SignatureECDSA256",
        "com.jcraft.jsch.jce.SignatureECDSA384",
        "com.jcraft.jsch.jce.SignatureECDSA521",
        "com.jcraft.jsch.jce.SignatureRSASHA256",
        "com.jcraft.jsch.jce.SignatureRSASHA512",
        "com.jcraft.jsch.jce.AES128GCM",
        "com.jcraft.jsch.jce.AES256GCM",
        "com.jcraft.jsch.jce.AES128CTR",
        "com.jcraft.jsch.jce.AES192CTR",
        "com.jcraft.jsch.jce.AES256CTR",
        "com.jcraft.jsch.jce.AES128CBC",
        "com.jcraft.jsch.jce.AES192CBC",
        "com.jcraft.jsch.jce.AES256CBC",
        "com.jcraft.jsch.jce.TripleDESCBC",
        "com.jcraft.jsch.jce.HMACSHA256ETM",
        "com.jcraft.jsch.jce.HMACSHA512ETM",
        "com.jcraft.jsch.jce.HMACSHA256",
        "com.jcraft.jsch.jce.HMACSHA512",
        "com.jcraft.jsch.jbcrypt.JBCrypt",
        "com.jcraft.jsch.jce.PBKDF2",
        "com.jcraft.jsch.jce.Random",
        "com.jcraft.jsch.UserAuthNone",
        "com.jcraft.jsch.UserAuthPassword",
        "com.jcraft.jsch.UserAuthKeyboardInteractive",
        "com.jcraft.jsch.UserAuthPublicKey",
    ],
)
internal class SftpNativeReflection
