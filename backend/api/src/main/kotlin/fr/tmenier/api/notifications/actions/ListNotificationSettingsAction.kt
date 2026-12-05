package fr.tmenier.api.notifications.actions

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.databases.mappers.NotificationMapper
import tmenier.fr.databases.repositories.NotificationRepository

@ApplicationScoped
class ListNotificationSettingsAction(
    private val notificationRepository: NotificationRepository,
) {
    fun execute(revealWebhookUrls: Boolean) = notificationRepository.getAll().map { NotificationMapper.toShowDto(it, revealWebhookUrls) }
}
