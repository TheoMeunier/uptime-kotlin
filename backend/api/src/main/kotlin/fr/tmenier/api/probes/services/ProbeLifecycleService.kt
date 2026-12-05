package fr.tmenier.api.probes.services

import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.repositories.ProbeCheckTaskRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class ProbeLifecycleService(
    private val probeRepository: ProbeRepository,
    private val incidentRepository: IncidentRepository,
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
) {
    @Transactional
    fun edit(
        dto: StoreProbeDto,
        notifications: List<UUID>,
        now: Instant = Instant.now(),
    ): Boolean {
        val probe = probeRepository.findByIdForUpdate(dto.id) ?: return false

        val effects = ProbeLifecycle.applyEdit(probe, dto, now)
        if (effects.closeOpenIncident) {
            incidentRepository.close(probe.id, now, IncidentClosedReason.PROBE_DISABLED)
        }
        probeRepository.replaceNotifications(probe, notifications)
        probeRepository.persist(probe)
        probeCheckTaskRepository.reschedulePendingRetries(probe.id, probe.intervalRetry)
        return true
    }

    @Transactional
    fun switch(
        probeId: UUID,
        enabled: Boolean,
        now: Instant = Instant.now(),
    ): Boolean {
        val probe = probeRepository.findByIdForUpdate(probeId) ?: return false

        val effects = ProbeLifecycle.applySwitch(probe, enabled, now)
        if (effects.cancelPendingChecks) probeCheckTaskRepository.cancelPending(probeId)
        if (effects.closeOpenIncident) {
            incidentRepository.close(probe.id, now, IncidentClosedReason.PROBE_DISABLED)
        }
        probeRepository.persist(probe)
        return true
    }
}
