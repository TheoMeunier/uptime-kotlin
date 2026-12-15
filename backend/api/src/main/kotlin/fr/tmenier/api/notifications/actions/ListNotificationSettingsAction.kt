package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.dtos.ShowNotificationsDto
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.crypto.EncryptionService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListNotificationSettingsAction(
    private val notificationRepository: NotificationRepository,
    private val encryptionService: EncryptionService,
    private val tagRepository: TagRepository,
) {
    fun execute(revealWebhookUrls: Boolean): List<ShowNotificationsDto> {
        val tagIds = tagRepository.tagIdsByNotification()

        return notificationRepository.getAll().map {
            NotificationMapper.toShowDto(it, tagIds[it.id].orEmpty(), revealWebhookUrls, ::revealUrl)
        }
    }

    private fun revealUrl(url: String): String = runCatching { encryptionService.decryptIfEncrypted(url) }.getOrDefault("")
}
