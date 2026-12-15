package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.dtos.ListNotificationsDto
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListNotificationsAction(
    private val notificationRepository: NotificationRepository,
    private val tagRepository: TagRepository,
) {
    fun execute(): List<ListNotificationsDto> {
        val tagIds = tagRepository.tagIdsByNotification()

        return notificationRepository.getAll().map { NotificationMapper.toSmallDto(it, tagIds[it.id].orEmpty()) }
    }
}
