package fr.tmenier.core.probes.checks.kafka

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.describeWithRootCause
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProbeProtocolKafka(
    private val healthCheck: KafkaHealthCheck,
) : ProbeProtocolAbstract<ProbeContent.Kafka>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Kafka,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            healthCheck.check(content, timeoutSeconds(probe))
            val responseTime = getResponseTime(start)
            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = responseTime,
                message = "Kafka message produced successfully in ${responseTime}ms",
                runAt = start,
            )
        } catch (error: Exception) {
            logger.debug(error) { "Kafka check failed for probe ${probe.id}" }
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "Kafka producer failed: ${error.describeWithRootCause()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.KAFKA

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
