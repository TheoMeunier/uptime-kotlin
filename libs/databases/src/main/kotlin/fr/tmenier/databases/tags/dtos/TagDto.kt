package fr.tmenier.databases.tags.dtos

import fr.tmenier.databases.tags.model.TagColor
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class TagDto(
    val id: UUID,
    val name: String,
    val color: TagColor,
    val probeIds: List<UUID>,
    val maintenances: List<String>,
    val notifications: List<String>,
)
