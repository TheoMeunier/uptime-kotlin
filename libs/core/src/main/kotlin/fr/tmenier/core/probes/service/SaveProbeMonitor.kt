package fr.tmenier.core.probes.service

import fr.tmenier.core.notifications.service.NotificationService
import fr.tmenier.core.notifications.service.OutageWindow
import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.dtos.StoreProbeMonitorLogDto
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class SaveProbeMonitor(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
    private val notificationService: NotificationService,
    private val incidentRepository: IncidentRepository,
) {
    @Transactional
    fun saveProbeMonitorLog(
        probeId: UUID,
        runAt: Instant,
        result: ProbeResult,
        checkTaskId: UUID = UUID.randomUUID(),
    ): Boolean {
        if (probeMonitorRepository.existsByCheckTaskId(checkTaskId)) return false

        val probe = probeRepository.findByIdForUpdate(probeId) ?: return false
        if (!probe.enabled) return false

        val underMaintenance =
            maintenanceOccurrenceRepository.isProbeUnderMaintenance(
                probeId = probe.id,
                at = runAt,
            )

        val alertedStatus = probe.alertedStatus
        val outageStart = probe.failingSince
        probe.status = result.status
        probe.failingSince = OutageWindow.startAfter(outageStart, result.status, runAt)
        probe.lastRun = runAt

        result.tlsCheckedAt?.let { probe.tlsCheckedAt = it }
        result.tlsExpiresAt?.let { probe.tlsExpiresAt = it }

        probeMonitorRepository.store(
            StoreProbeMonitorLogDto(
                runAt = runAt,
                message = result.message,
                status = result.status,
                responseTime = result.responseTime,
                probe = ProbeMapper.toDto(probe),
                checkTaskId = checkTaskId,
                underMaintenance = underMaintenance,
            ),
        )

        if (underMaintenance) {
            logger.info {
                "Suppressed notifications for Probe Check $checkTaskId: probe=${probe.id} is under maintenance at $runAt " +
                    "(status=${result.status}, last announced=$alertedStatus)"
            }
            return true
        }

        val acknowledged =
            result.status == ProbeMonitorLogStatus.FAILURE &&
                alertedStatus == ProbeMonitorLogStatus.FAILURE &&
                incidentRepository.findOpen(probe.id)?.acknowledgedAt != null

        val event =
            notificationService.announce(
                probe = probe,
                checkTaskId = checkTaskId,
                result = result,
                at = runAt,
                outageStart = outageStart,
                acknowledged = acknowledged,
            )

        when (event) {
            NotificationEvent.FAILURE ->
                incidentRepository.open(
                    probe = probe,
                    startedAt = probe.failingSince ?: runAt,
                    confirmedAt = runAt,
                    message = result.message,
                    checkTaskId = checkTaskId,
                )

            NotificationEvent.RECOVERY ->
                incidentRepository.close(
                    probeId = probe.id,
                    at = runAt,
                    reason = IncidentClosedReason.RECOVERY,
                    checkTaskId = checkTaskId,
                )

            NotificationEvent.DEGRADED, NotificationEvent.REMINDER, NotificationEvent.NONE -> Unit
        }

        return true
    }
}
