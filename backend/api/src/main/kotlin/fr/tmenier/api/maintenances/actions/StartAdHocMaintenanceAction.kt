package fr.tmenier.api.maintenances.actions

import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.api.maintenances.requests.StartAdHocMaintenanceRequest
import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock
import java.util.UUID

@ApplicationScoped
class StartAdHocMaintenanceAction(
    private val probeRepository: ProbeRepository,
    private val saveMaintenanceAction: SaveMaintenanceAction,
    private val clock: Clock,
) {
    @Transactional
    fun execute(
        probeId: UUID,
        payload: StartAdHocMaintenanceRequest,
    ): UUID {
        val probe =
            probeRepository.findByIdOrNull(probeId)
                ?: throw NotFoundException("Probe not found: $probeId")

        val request =
            SaveMaintenanceRequest().apply {
                title = payload.title?.trim()?.ifEmpty { null } ?: "Maintenance — ${probe.name}"
                startsAt = clock.instant()
                durationSeconds = payload.durationMinutes * SECONDS_PER_MINUTE
                recurrence = MaintenanceRecurrence.ONCE
                timezone = "UTC"
                active = true
                isPublic = true
                probeIds = listOf(probeId)
            }

        return saveMaintenanceAction.execute(request)
    }

    companion object {
        private const val SECONDS_PER_MINUTE = 60
    }
}
