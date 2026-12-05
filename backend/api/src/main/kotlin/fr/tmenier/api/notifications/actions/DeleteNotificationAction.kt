package fr.tmenier.api.notifications.actions

import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import tmenier.fr.databases.repositories.NotificationRepository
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
