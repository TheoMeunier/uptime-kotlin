package fr.tmenier.api.maintenances.actions

import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class CancelMaintenanceOccurrenceAction(
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
) {
    fun execute(occurrenceId: UUID) {
        if (!maintenanceOccurrenceRepository.cancel(occurrenceId)) {
            throw NotFoundException("Maintenance occurrence not found: $occurrenceId")
        }
    }
}
