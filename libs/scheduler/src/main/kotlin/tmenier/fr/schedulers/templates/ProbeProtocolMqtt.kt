package tmenier.fr.schedulers.templates

import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.MqttHealthCheck
import java.net.SocketTimeoutException

@ApplicationScoped
class ProbeProtocolMqtt(
    private val healthCheck: MqttHealthCheck,
    private val encryptionService: EncryptionService,
) : ProbeProtocolAbstract<ProbeContent.Mqtt>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Mqtt,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()
        val timeout = timeoutOf(probe)

        return try {
            val plain = content.copy(password = content.password?.let(encryptionService::decryptIfEncrypted))
            val result = healthCheck.check(plain, timeout)
            val responseTime = getResponseTime(start)
            val roundTrip =
                result.roundTripMs?.let { "; message received back on \"${content.topic}\" in ${it}ms" }.orEmpty()

            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = responseTime,
                message = "MQTT broker accepted the connection as \"${result.clientId}\" in ${responseTime}ms$roundTrip",
                runAt = start,
            )
        } catch (error: Exception) {
            val reason =
                if (error is SocketTimeoutException) "timed out after ${timeout.toSeconds()}s" else error.describe()
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "MQTT check failed: $reason",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.MQTT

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
