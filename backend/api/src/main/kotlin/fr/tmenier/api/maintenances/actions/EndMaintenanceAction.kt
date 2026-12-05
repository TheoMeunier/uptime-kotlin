package fr.tmenier.api.maintenances.actions

import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import jakarta.enterprise.context.ApplicationScoped
import java.time.Clock
import java.util.UUID

@ApplicationScoped
class EndMaintenanceAction(
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
    private val clock: Clock,
) {
    fun execute(maintenanceId: UUID): Boolean = maintenanceOccurrenceRepository.endNow(maintenanceId, clock.instant())
}
