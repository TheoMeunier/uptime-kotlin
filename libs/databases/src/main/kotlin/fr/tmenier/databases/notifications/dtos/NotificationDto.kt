package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationChannel
import java.util.UUID

data class NotificationDto(
    val id: UUID,
    val name: String,
    val type: NotificationChannel,
    val isDefault: Boolean,
    val content: NotificationContent,
)
