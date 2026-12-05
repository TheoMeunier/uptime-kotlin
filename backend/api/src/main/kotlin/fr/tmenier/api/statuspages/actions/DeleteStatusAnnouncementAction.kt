package fr.tmenier.api.statuspages.actions

import fr.tmenier.databases.statuspages.repositories.StatusAnnouncementRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteStatusAnnouncementAction(
    private val statusAnnouncementRepository: StatusAnnouncementRepository,
) {
    @Transactional
    fun execute(announcementId: UUID) {
        statusAnnouncementRepository.delete(announcementId)
    }
}
