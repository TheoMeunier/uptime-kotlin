package fr.tmenier.api.maintenances.actions

import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteMaintenanceAction(
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
) {
    @Transactional
    fun execute(maintenanceId: UUID) {
        if (!maintenanceWindowRepository.delete(maintenanceId)) {
            throw NotFoundException("Maintenance not found")
        }
    }
}
