package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListNotificationsAction(
    private val notificationRepository: NotificationRepository,
) {
    fun execute() = notificationRepository.getAll().map { NotificationMapper.toSmallDto(it) }
}
