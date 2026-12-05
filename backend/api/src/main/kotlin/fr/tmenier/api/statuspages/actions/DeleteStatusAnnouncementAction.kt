package fr.tmenier.api.statuspages.actions

import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import tmenier.fr.databases.repositories.StatusAnnouncementRepository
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
