package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationChannel
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class NotificationDto(
    val id: UUID,
    val name: String,
    val type: NotificationChannel,
    val isDefault: Boolean,
    val content: NotificationContent,
)
