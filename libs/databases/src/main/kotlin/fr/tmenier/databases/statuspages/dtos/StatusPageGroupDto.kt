package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.probes.dtos.ProbeListDTO
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class StatusPageGroupDto(
    val name: String?,
    val probes: List<ProbeListDTO>,
)
