package fr.tmenier.databases.tags.dtos

import fr.tmenier.databases.tags.model.TagColor
import java.util.UUID

data class SaveTagDto(
    val id: UUID,
    val name: String,
    val color: TagColor,
)
