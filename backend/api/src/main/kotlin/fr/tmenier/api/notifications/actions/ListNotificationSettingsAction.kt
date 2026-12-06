package fr.tmenier.api.notifications.actions

import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.platform.crypto.EncryptionService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListNotificationSettingsAction(
    private val notificationRepository: NotificationRepository,
    private val encryptionService: EncryptionService,
) {
    fun execute(revealWebhookUrls: Boolean) =
        notificationRepository.getAll().map { NotificationMapper.toShowDto(it, revealWebhookUrls, ::revealUrl) }

    // A webhook URL may be stored encrypted or in plain text. One that cannot be decrypted is sent back empty, so the admin re-enters it.
    private fun revealUrl(url: String): String = runCatching { encryptionService.decryptIfEncrypted(url) }.getOrDefault("")
}
