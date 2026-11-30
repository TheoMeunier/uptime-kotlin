package tmenier.fr.schedulers.templates

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.common.utils.ModbusExpectedValue
import tmenier.fr.common.utils.describe
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.ModbusTcpHealthCheck

@ApplicationScoped
class ProbeProtocolModbusTcp(
    private val healthCheck: ModbusTcpHealthCheck,
) : ProbeProtocolAbstract<ProbeContent.ModbusTcp>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.ModbusTcp,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            val expected = ModbusExpectedValue.parse(content.expectedValue, content.registerType, content.count)
            val values = healthCheck.read(content, timeoutSeconds(probe))
            val responseTime = getResponseTime(start)
            val read = summarize(values)

            if (expected != null && expected != values) {
                ProbeResult(
                    status = failureStatus(isLastAttempt, probe),
                    responseTime = responseTime,
                    message = "Modbus TCP value mismatch: expected ${ModbusExpectedValue.format(expected)}, read $read",
                    runAt = start,
                )
            } else {
                ProbeResult(
                    status = ProbeMonitorLogStatus.SUCCESS,
                    responseTime = responseTime,
                    message = "Modbus TCP read successful in ${responseTime}ms (value: $read)",
                    runAt = start,
                )
            }
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "Modbus TCP read failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.MODBUS_TCP

    private fun summarize(values: List<Int>): String =
        if (values.size <= MAX_VALUES_IN_MESSAGE) {
            ModbusExpectedValue.format(values)
        } else {
            ModbusExpectedValue.format(values.take(MAX_VALUES_IN_MESSAGE)) + ",… (${values.size} values)"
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

    private companion object {
        const val MAX_VALUES_IN_MESSAGE = 10
    }
}
