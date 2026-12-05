package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.databases.dtos.ProbeListDTO

@RegisterForReflection
data class StatusPageGroupDto(
    val name: String?,
    val probes: List<ProbeListDTO>,
)
