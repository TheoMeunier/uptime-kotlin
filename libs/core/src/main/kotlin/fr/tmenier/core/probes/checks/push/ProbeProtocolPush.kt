package fr.tmenier.core.probes.checks.push

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProbeProtocolPush(
    private val probePushStateRepository: ProbePushStateRepository,
) : ProbeProtocolAbstract<ProbeContent.Push>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Push,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val now = now()
        val state =
            probePushStateRepository.findByProbeId(probe.id)
                ?: return ProbeResult(
                    status = ProbeMonitorLogStatus.FAILURE,
                    responseTime = 0,
                    message = "Push URL missing: save the monitor again to generate one",
                    runAt = now,
                )

        val verdict =
            PushHeartbeatPolicy.evaluate(
                now = now,
                armedAt = state.armedAt,
                lastPushAt = state.lastPushAt,
                lastPushSignal = state.lastPushSignal,
                lastPushMessage = state.lastPushMessage,
                periodSeconds = content.periodSeconds,
                graceSeconds = content.graceSeconds,
            )

        return ProbeResult(
            status = verdict.status,
            responseTime = 0,
            message = verdict.message,
            runAt = now,
        )
    }

    override val protocol = ProbeProtocol.PUSH
}
