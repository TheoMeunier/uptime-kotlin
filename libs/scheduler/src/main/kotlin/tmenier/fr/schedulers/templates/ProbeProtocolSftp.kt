package tmenier.fr.schedulers.templates

import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.SftpCheckResult
import tmenier.fr.schedulers.services.SftpHealthCheck
import java.time.temporal.ChronoUnit

@ApplicationScoped
class ProbeProtocolSftp(
    private val healthCheck: SftpHealthCheck,
) : ProbeProtocolAbstract<ProbeContent.Sftp>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Sftp,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            val result = healthCheck.check(content, timeoutSeconds(probe))
            val responseTime = getResponseTime(start)
            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = responseTime,
                message = successMessage(responseTime, result, pinned = content.hostKeyFingerprint != null),
                runAt = start,
            )
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "SFTP check failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.SFTP

    internal fun successMessage(
        responseTime: Long,
        result: SftpCheckResult,
        pinned: Boolean,
    ): String =
        buildString {
            append("SFTP login successful in ${responseTime}ms")
            result.path?.let { path ->
                append(if (path.directory) ", directory " else ", file ")
                append(path.path)
                if (!path.directory) append(" (${path.size} bytes)")
                path.modifiedAt?.let { append(", modified ${it.truncatedTo(ChronoUnit.SECONDS)}") }
            }
            if (!pinned && result.hostKeyFingerprint.isNotEmpty()) {
                append(". Host key not pinned: ${result.hostKeyFingerprint}")
            }
        }

    private fun failureStatus(
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus =
        if (isLastAttempt || probe.status == ProbeMonitorLogStatus.FAILURE) {
            ProbeMonitorLogStatus.FAILURE
        } else {
            ProbeMonitorLogStatus.WARNING
        }
}
