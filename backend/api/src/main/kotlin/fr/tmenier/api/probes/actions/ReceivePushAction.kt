package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.PushReceiveOutcome
import fr.tmenier.databases.probes.model.PushSignal
import fr.tmenier.databases.probes.repositories.ProbeCheckTaskRepository
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository.Companion.TOKEN_FORMAT
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant

@ApplicationScoped
class ReceivePushAction(
    private val probePushStateRepository: ProbePushStateRepository,
    private val probeRepository: ProbeRepository,
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
) {
    @Transactional
    fun execute(
        token: String,
        signal: PushSignal,
        message: String?,
        now: Instant = Instant.now(),
    ): PushReceiveOutcome {
        if (!TOKEN_FORMAT.matches(token)) return PushReceiveOutcome.NOT_FOUND

        val state = probePushStateRepository.findByTokenForUpdate(token) ?: return PushReceiveOutcome.NOT_FOUND
        val probe = probeRepository.findByIdOrNull(state.probeId)
        if (probe == null || probe.protocol != ProbeProtocol.PUSH) return PushReceiveOutcome.NOT_FOUND
        if (!probe.enabled) return PushReceiveOutcome.PAUSED

        state.lastPushAt = now
        state.lastPushSignal = signal
        state.lastPushMessage = message?.trim()?.take(MAX_MESSAGE_LENGTH)?.ifEmpty { null }
        state.pushCount += 1

        val changesState =
            when (signal) {
                PushSignal.UP -> probe.status == ProbeMonitorLogStatus.FAILURE || probe.status == ProbeMonitorLogStatus.WARNING
                PushSignal.DOWN -> probe.status != ProbeMonitorLogStatus.FAILURE
            }
        if (changesState) {
            logger.info { "Push received for probe ${probe.id} (signal=$signal, status=${probe.status}): checking now" }
            probeCheckTaskRepository.requestImmediateCheck(probe.id, now)
        }

        return PushReceiveOutcome.ACCEPTED
    }

    companion object {
        private const val MAX_MESSAGE_LENGTH = 500
    }
}
