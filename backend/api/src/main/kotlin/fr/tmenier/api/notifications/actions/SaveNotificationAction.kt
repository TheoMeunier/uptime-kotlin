package fr.tmenier.api.notifications.actions

import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.services.ResolveNotificationContentService
import fr.tmenier.databases.notifications.dtos.NotificationDto
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class SaveNotificationAction(
    private val notificationChanelRepository: NotificationRepository,
    private val getNotificationContentService: ResolveNotificationContentService,
) {
    @Transactional
    fun execute(
        payload: BaseSaveNotificationRequest,
        notificationId: UUID? = null,
    ): UUID {
        val isUpdate = notificationId != null
        val existingNotification =
            if (isUpdate) {
                NotificationMapper.toDto(notificationChanelRepository.findById(notificationId), withSecrets = true)
            } else {
                null
            }

        val dto =
            NotificationDto(
                id = notificationId ?: UUID.randomUUID(),
                name = payload.name,
                type = payload.notificationType,
                isDefault = payload.isDefault ?: false,
                content = getNotificationContentService.resolve(payload, isUpdate, existingNotification),
            )

        if (isUpdate) {
            notificationChanelRepository.update(dto)
        } else {
            notificationChanelRepository.save(dto)
        }

        return dto.id
    }
}
