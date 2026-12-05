package fr.tmenier.core.probes.checks.postgresql

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProbeProtocolPostgreSql(
    private val healthCheck: PostgreSqlHealthCheck,
) : ProbeProtocolAbstract<ProbeContent.PostgreSql>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.PostgreSql,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            healthCheck.check(content, timeoutSeconds(probe))
            val responseTime = getResponseTime(start)
            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = responseTime,
                message = "PostgreSQL connection successful in ${responseTime}ms",
                runAt = start,
            )
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "PostgreSQL connection failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.POSTGRESQL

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
