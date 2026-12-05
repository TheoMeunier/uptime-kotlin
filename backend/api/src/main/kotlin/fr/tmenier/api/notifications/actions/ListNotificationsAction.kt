package fr.tmenier.api.notifications.actions

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.databases.mappers.NotificationMapper
import tmenier.fr.databases.repositories.NotificationRepository

@ApplicationScoped
class ListNotificationsAction(
    private val notificationRepository: NotificationRepository,
) {
    fun execute() = notificationRepository.getAll().map { NotificationMapper.toSmallDto(it) }
}
