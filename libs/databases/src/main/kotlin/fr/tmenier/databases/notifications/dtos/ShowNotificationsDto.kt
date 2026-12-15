package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationChannel
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ShowNotificationsDto(
    val id: UUID,
    val name: String,
    val notificationType: NotificationChannel,
    val isDefault: Boolean,
    val content: NotificationContent,
    val createdAt: Instant,
    val tagIds: List<UUID> = emptyList(),
)
