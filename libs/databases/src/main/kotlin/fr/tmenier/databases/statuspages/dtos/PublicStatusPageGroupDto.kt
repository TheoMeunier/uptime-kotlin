package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.probes.dtos.ProbeStatusDTO
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class PublicStatusPageGroupDto(
    val name: String?,
    val items: List<ProbeStatusDTO>,
)
