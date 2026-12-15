package fr.tmenier.databases.notifications.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class ListNotificationsDto(
    val id: UUID,
    val name: String,
    val isDefault: Boolean,
    val tagIds: List<UUID> = emptyList(),
)
