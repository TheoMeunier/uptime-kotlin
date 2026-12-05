package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class SaveStatusPageGroupDto(
    val name: String?,
    val probeIds: List<UUID>,
)
