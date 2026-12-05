package fr.tmenier.core.probes.checks.sftp

import com.jcraft.jsch.HostKeyRepository
import com.jcraft.jsch.JSchException
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.platform.crypto.EncryptionService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.Base64

class SftpHealthCheckTest {
    private val healthCheck = JschSftpHealthCheck(EncryptionService("0123456789abcdef0123456789abcdef"))

    private val ed25519HostKey = Base64.getDecoder().decode("AAAAC3NzaC1lZDI1NTE5AAAAIMwuUteLJfqz2V10xoMpJeOwuFerJ1EB+YG0U8vBlBq9")
    private val ed25519Fingerprint = "SHA256:gKO/9b30K7ddenxn5kvnjS1aSN+vSRRx4Zh9rTnMzss"

    @Test
    fun `computes the OpenSSH SHA256 fingerprint of a host key`() {
        assertEquals(ed25519Fingerprint, PinnedHostKeyRepository.fingerprint(ed25519HostKey))
    }

    @Test
    fun `accepts any host key when none is pinned and remembers it`() {
        val repository = PinnedHostKeyRepository(expectedFingerprint = null)

        assertEquals(HostKeyRepository.OK, repository.check("files.example.com", ed25519HostKey))
        assertEquals(ed25519Fingerprint, repository.presented)
    }

    @Test
    fun `accepts the pinned host key`() {
        val repository = PinnedHostKeyRepository(ed25519Fingerprint)

        assertEquals(HostKeyRepository.OK, repository.check("[files.example.com]:2222", ed25519HostKey))
    }

    @Test
    fun `aborts before authentication when the host key does not match`() {
        val repository = PinnedHostKeyRepository("SHA256:47DEQpj8HBSa+/TImW+5JCeuQeRkm5NMpJWZG3hSuFU")

        val error = assertThrows<HostKeyMismatchException> { repository.check("files.example.com", ed25519HostKey) }

        assertTrue(error.message!!.contains("SHA256:47DEQpj8HBSa+/TImW+5JCeuQeRkm5NMpJWZG3hSuFU"))
        assertTrue(error.message!!.contains(ed25519Fingerprint))
    }

    @Test
    fun `normalizes pasted private keys`() {
        assertEquals(
            "-----BEGIN OPENSSH PRIVATE KEY-----\nabc\n-----END OPENSSH PRIVATE KEY-----\n",
            healthCheck.normalizePrivateKey("  -----BEGIN OPENSSH PRIVATE KEY-----\r\nabc\r\n-----END OPENSSH PRIVATE KEY-----\r\n\r\n"),
        )
    }

    @Test
    fun `describes authentication and network failures without secrets`() {
        val content = content()

        assertEquals(
            "Authentication failed for user backup (password)",
            healthCheck.describe(JSchException("Auth fail for methods 'password,keyboard-interactive'"), content),
        )
        assertEquals(
            "Authentication failed for user backup (private key)",
            healthCheck.describe(JSchException("Auth cancel"), content.copy(authMethod = SftpAuthMethod.PRIVATE_KEY)),
        )
        assertEquals(
            "Unknown host files.example.com",
            healthCheck.describe(JSchException("java.net.UnknownHostException: files.example.com", UnknownHostException()), content),
        )
        assertEquals(
            "Connection refused by files.example.com:2222",
            healthCheck.describe(JSchException("java.net.ConnectException: Connection refused", ConnectException()), content),
        )
    }

    @Test
    fun `rejects a private key it cannot load`() {
        val error =
            assertThrows<SftpCheckException> {
                healthCheck.check(
                    content(
                        authMethod = SftpAuthMethod.PRIVATE_KEY,
                        privateKey = "-----BEGIN OPENSSH PRIVATE KEY-----\nnope\n-----END OPENSSH PRIVATE KEY-----",
                    ),
                    5,
                )
            }

        assertTrue(error.message!!.startsWith("Cannot load the private key"))
    }

    @Test
    fun `asks for the passphrase of an encrypted private key before connecting`() {
        val error =
            assertThrows<SftpCheckException> {
                healthCheck.check(content(authMethod = SftpAuthMethod.PRIVATE_KEY, privateKey = ENCRYPTED_ED25519_KEY), 5)
            }

        assertEquals("The private key is encrypted: enter its passphrase in the monitor", error.message)
    }

    @Test
    fun `reports a wrong passphrase before connecting`() {
        val error =
            assertThrows<SftpCheckException> {
                healthCheck.check(
                    content(authMethod = SftpAuthMethod.PRIVATE_KEY, privateKey = ENCRYPTED_ED25519_KEY).copy(privateKeyPassphrase = "wrong"),
                    5,
                )
            }

        assertTrue(error.message!!.startsWith("Cannot load the private key (wrong passphrase"))
    }

    private fun content(
        authMethod: SftpAuthMethod = SftpAuthMethod.PASSWORD,
        privateKey: String = "",
    ) = ProbeContent.Sftp(
        hostname = "files.example.com",
        port = 2222,
        username = "backup",
        authMethod = authMethod,
        password = "secret",
        privateKey = privateKey,
    )

    private companion object {
        val ENCRYPTED_ED25519_KEY =
            """
            -----BEGIN OPENSSH PRIVATE KEY-----
            b3BlbnNzaC1rZXktdjEAAAAACmFlczI1Ni1jdHIAAAAGYmNyeXB0AAAAGAAAABAL
            4U+Wts141afKXQtU6i0fAAAAEAAAAAEAAAAzAAAAC3NzaC1lZDI1NTE5AAAAIMHd
            Fc+HsXJREDTxApn8ME5mZAcA3AIu0TlQv3H6T5ulAAAAkFZR58BwamnVYTrdnQb1
            gKmBDhZm0+RI6k4ccWmLPtCKDvautiTzawj3PvQ2MyvcnP+FXnsrW0Oj2XmO0XFz
            Nys+M/QjjLrfQ/+yf5bWO1qadweZXU3NtEq5psyzxXuVdYFhtqXz7DXGFNmouhMD
            +vCi6lJGlh4FnMOX+QWhLsvL5JR/R+zxEbo5FxTB5Wceog==
            -----END OPENSSH PRIVATE KEY-----
            """.trimIndent()
    }
}
