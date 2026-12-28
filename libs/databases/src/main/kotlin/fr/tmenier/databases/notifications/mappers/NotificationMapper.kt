package fr.tmenier.databases.notifications.mappers

import fr.tmenier.databases.notifications.dtos.ListNotificationsDto
import fr.tmenier.databases.notifications.dtos.NotificationDto
import fr.tmenier.databases.notifications.dtos.ShowNotificationsDto
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import java.util.UUID

object NotificationMapper {
    fun toEntity(dto: NotificationDto): NotificationsChannelEntity =
        NotificationsChannelEntity().apply {
            id = dto.id
            name = dto.name
            type = dto.type
            isDefault = dto.isDefault
            content = NotificationContentMapper.toEntity(dto.content).first
        }

    fun toDto(
        entity: NotificationsChannelEntity,
        withSecrets: Boolean = false,
    ): NotificationDto =
        NotificationDto(
            id = entity.id,
            name = entity.name,
            type = entity.type,
            isDefault = entity.isDefault,
            content = NotificationContentMapper.toDTO(entity, isPassword = !withSecrets),
        )

    fun toSmallDto(
        entity: NotificationsChannelEntity,
        tagIds: List<UUID> = emptyList(),
    ): ListNotificationsDto =
        ListNotificationsDto(
            id = entity.id,
            name = entity.name,
            isDefault = entity.isDefault,
            tagIds = tagIds,
        )

    fun toShowDto(
        entity: NotificationsChannelEntity,
        tagIds: List<UUID> = emptyList(),
        revealWebhookUrls: Boolean = false,
        decrypt: (String) -> String = { it },
    ): ShowNotificationsDto =
        ShowNotificationsDto(
            id = entity.id,
            name = entity.name,
            notificationType = entity.type,
            content =
                NotificationContentMapper
                    .withoutTokens(NotificationContentMapper.toDTO(entity, false))
                    .let {
                        if (revealWebhookUrls) {
                            NotificationContentMapper.mapWebhookSecrets(it, decrypt)
                        } else {
                            NotificationContentMapper.withoutWebhookSecrets(it)
                        }
                    },
            isDefault = entity.isDefault,
            createdAt = entity.createdAt,
            tagIds = tagIds,
        )
}
