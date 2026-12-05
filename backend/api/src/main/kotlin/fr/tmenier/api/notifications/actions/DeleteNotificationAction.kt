package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteNotificationAction(
    private val notificationRepository: NotificationRepository,
) {
    @Transactional
    fun execute(id: UUID) {
        notificationRepository.delete(id)
    }
}
