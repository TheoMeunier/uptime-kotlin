package fr.tmenier.core.probes.checks.rabbitmq

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProbeProtocolRabbitMq(
    private val healthCheck: RabbitMqHealthCheck,
) : ProbeProtocolAbstract<ProbeContent.RabbitMq>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.RabbitMq,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            healthCheck.check(content, timeoutSeconds(probe))
            val responseTime = getResponseTime(start)
            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = responseTime,
                message = "RabbitMQ management nodes healthy in ${responseTime}ms",
                runAt = start,
            )
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "RabbitMQ health check failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.RABBITMQ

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
