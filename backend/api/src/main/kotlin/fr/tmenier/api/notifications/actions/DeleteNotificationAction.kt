package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteNotificationAction(
    private val notificationRepository: NotificationRepository,
) {
    @Transactional
    fun execute(id: UUID) {
        if (!notificationRepository.delete(id)) {
            throw NotFoundException("Notification not found")
        }
    }
}
