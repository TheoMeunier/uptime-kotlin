package fr.tmenier.core.incidents.service

import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class IncidentLifecycleService(
    private val incidentRepository: IncidentRepository,
) {
    fun isAcknowledged(
        probeId: UUID,
        status: ProbeMonitorLogStatus,
        alertedStatus: ProbeMonitorLogStatus,
    ): Boolean =
        status == ProbeMonitorLogStatus.FAILURE &&
            alertedStatus == ProbeMonitorLogStatus.FAILURE &&
            incidentRepository.findOpen(probeId)?.acknowledgedAt != null

    fun onNotificationEvent(
        event: NotificationEvent,
        probe: ProbeEntity,
        at: Instant,
        message: String,
        checkTaskId: UUID,
    ) {
        when (event) {
            NotificationEvent.FAILURE ->
                incidentRepository.open(
                    probe = probe,
                    startedAt = probe.failingSince ?: at,
                    confirmedAt = at,
                    message = message,
                    checkTaskId = checkTaskId,
                )

            NotificationEvent.RECOVERY ->
                incidentRepository.close(
                    probeId = probe.id,
                    at = at,
                    reason = IncidentClosedReason.RECOVERY,
                    checkTaskId = checkTaskId,
                )

            NotificationEvent.DEGRADED, NotificationEvent.REMINDER, NotificationEvent.NONE -> Unit
        }
    }

    fun closeBecauseProbeDisabled(
        probeId: UUID,
        at: Instant,
    ) {
        incidentRepository.close(probeId, at, IncidentClosedReason.PROBE_DISABLED)
    }
}
