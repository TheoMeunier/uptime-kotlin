package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListNotificationSettingsAction(
    private val notificationRepository: NotificationRepository,
) {
    fun execute(revealWebhookUrls: Boolean) = notificationRepository.getAll().map { NotificationMapper.toShowDto(it, revealWebhookUrls) }
}
