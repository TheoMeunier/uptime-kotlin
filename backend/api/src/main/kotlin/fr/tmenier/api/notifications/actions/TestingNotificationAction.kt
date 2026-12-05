package fr.tmenier.api.notifications.actions

import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.services.ResolveNotificationContentService
import fr.tmenier.core.notifications.service.NotificationTestResult
import fr.tmenier.core.notifications.service.NotificationTestingDto
import fr.tmenier.core.notifications.service.NotificationTestingService
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class TestingNotificationAction(
    private val notificationTestingService: NotificationTestingService,
    private val resolveNotificationContentService: ResolveNotificationContentService,
    private val notificationRepository: NotificationRepository,
) {
    fun execute(
        payload: BaseSaveNotificationRequest,
        notificationId: UUID? = null,
    ): NotificationTestResult {
        val existing =
            notificationId?.let { id ->
                val entity = notificationRepository.findById(id)
                NotificationMapper.toDto(entity, withSecrets = true).takeIf { it.type == payload.notificationType }
            }

        val notification =
            NotificationTestingDto(
                type = payload.notificationType,
                content = resolveNotificationContentService.resolveForTesting(payload, existing),
            )

        return notificationTestingService.test(notification)
    }
}
