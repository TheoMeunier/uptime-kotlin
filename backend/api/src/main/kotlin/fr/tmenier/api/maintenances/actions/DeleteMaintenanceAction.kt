package fr.tmenier.api.maintenances.actions

import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteMaintenanceAction(
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
) {
    @Transactional
    fun execute(maintenanceId: UUID) {
        maintenanceWindowRepository.delete(maintenanceId)
    }
}
