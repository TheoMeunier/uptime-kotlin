package fr.tmenier.databases.statuspages.dtos

import java.util.UUID

data class SaveStatusPageGroupDto(
    val name: String?,
    val probeIds: List<UUID>,
)
