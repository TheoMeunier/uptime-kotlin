package fr.tmenier.core.probes.checks.sftp

import com.jcraft.jsch.JSch
import io.quarkus.runtime.annotations.RegisterForReflection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SftpNativeReflectionTest {
    private val registered =
        SftpNativeReflection::class.java
            .getAnnotation(RegisterForReflection::class.java)
            .classNames
            .toSet()

    @Test
    fun `registers every algorithm the SFTP session offers`() {
        val algorithms =
            listOf("kex", "server_host_key", "cipher.s2c", "mac.s2c", "PubkeyAcceptedAlgorithms")
                .flatMap { SESSION_CONFIG.getValue(it).split(',') }

        assertMapped(algorithms)
    }

    @Test
    fun `registers the helpers that key exchange, authentication and private keys load`() {
        assertMapped(
            listOf(
                "dh",
                "ecdh-sha2-nistp",
                "xdh",
                "sha-1",
                "sha-256",
                "sha-384",
                "sha-512",
                "md5",
                JSch.getConfig("FingerprintHash").lowercase(),
                "random",
                "userauth.none",
                "userauth.password",
                "userauth.keyboard-interactive",
                "userauth.publickey",
                "bcrypt",
                "pbkdf2",
                "aes128-cbc",
                "aes192-cbc",
                "aes256-cbc",
                "3des-cbc",
            ),
        )
    }

    @Test
    fun `registers only classes that exist`() {
        val missing = registered.filter { runCatching { Class.forName(it, false, javaClass.classLoader) }.isFailure }

        assertEquals(emptyList<String>(), missing)
    }

    private fun assertMapped(names: List<String>) {
        val unregistered = names.filter { JSch.getConfig(it) !in registered }.map { "$it -> ${JSch.getConfig(it)}" }

        assertTrue(unregistered.isEmpty(), "Add to SftpNativeReflection: $unregistered")
    }
}
