package fr.tmenier.core.probes.checks.tcp

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import java.net.InetSocketAddress
import java.net.Socket

@ApplicationScoped
class ProbeProtocolTcp : ProbeProtocolAbstract<ProbeContent.Tcp>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Tcp,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            Socket().use { socket ->
                socket.connect(
                    InetSocketAddress(
                        content.url,
                        content.tcpPort,
                    ),
                    timeoutOf(probe).toMillis().toInt(),
                )
                return ProbeResult(
                    status = ProbeMonitorLogStatus.SUCCESS,
                    responseTime = getResponseTime(start),
                    message = "TCP connection successful in ${getResponseTime(start)}ms",
                    runAt = start,
                )
            }
        } catch (e: Exception) {
            ProbeResult(
                status = getStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "TCP connection failed: ${e.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.TCP

    private fun getStatus(
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus {
        if (isLastAttempt) return ProbeMonitorLogStatus.FAILURE

        if (probe.status == ProbeMonitorLogStatus.FAILURE) return ProbeMonitorLogStatus.FAILURE

        return ProbeMonitorLogStatus.WARNING
    }
}
