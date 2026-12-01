package tmenier.fr.schedulers.templates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.SftpCheckException
import tmenier.fr.schedulers.services.SftpCheckResult
import tmenier.fr.schedulers.services.SftpHealthCheck
import tmenier.fr.schedulers.services.SftpPathInfo
import java.time.Instant
import java.util.UUID

class ProbeProtocolSftpTest {
    private val fingerprint = "SHA256:gKO/9b30K7ddenxn5kvnjS1aSN+vSRRx4Zh9rTnMzss"

    @Test
    fun `returns success and suggests the host key to pin`() {
        val executor = ProbeProtocolSftp { _, _ -> SftpCheckResult(hostKeyFingerprint = fingerprint) }

        val result = executor.execute(probe(), content(), true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertTrue(result.message.startsWith("SFTP login successful"))
        assertTrue(result.message.endsWith("Host key not pinned: $fingerprint"))
    }

    @Test
    fun `describes the checked file and stays quiet about a pinned key`() {
        val path = SftpPathInfo("/backups/latest.tar.gz", directory = false, size = 1024, modifiedAt = Instant.parse("2026-11-05T02:00:00.750Z"))
        val executor = ProbeProtocolSftp { _, _ -> SftpCheckResult(hostKeyFingerprint = fingerprint, path = path) }

        val result = executor.execute(probe(), content(hostKeyFingerprint = fingerprint), true)

        assertTrue(result.message.endsWith(", file /backups/latest.tar.gz (1024 bytes), modified 2026-11-05T02:00:00Z"))
        assertFalse(result.message.contains("not pinned"))
    }

    @Test
    fun `returns warning when a retry remains`() {
        val executor = ProbeProtocolSftp { _, _ -> throw SftpCheckException("Path /backups: not found") }

        val result = executor.execute(probe(), content(), false)

        assertEquals(ProbeMonitorLogStatus.WARNING, result.status)
        assertEquals("SFTP check failed: Path /backups: not found", result.message)
    }

    @Test
    fun `returns failure on the last attempt`() {
        val executor = ProbeProtocolSftp { _, _ -> throw SftpCheckException("Authentication failed for user backup (password)") }

        val result = executor.execute(probe(), content(), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("Authentication failed"))
    }

    @Test
    fun `passes the probe timeout to the health check`() {
        var received: Int? = null
        val executor =
            ProbeProtocolSftp(
                SftpHealthCheck { _, timeoutSeconds ->
                    received = timeoutSeconds
                    SftpCheckResult(hostKeyFingerprint = fingerprint)
                },
            )

        executor.execute(probe(timeout = 12), content(), true)

        assertEquals(12, received)
        assertEquals(ProbeProtocol.SFTP, executor.protocol)
    }

    private fun content(hostKeyFingerprint: String? = null) =
        ProbeContent.Sftp(
            hostname = "files.example.com",
            username = "backup",
            password = "secret",
            hostKeyFingerprint = hostKeyFingerprint,
        )

    private fun probe(timeout: Int = 5) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "SFTP test",
            interval = 60,
            timeout = timeout,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.SFTP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content(),
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
