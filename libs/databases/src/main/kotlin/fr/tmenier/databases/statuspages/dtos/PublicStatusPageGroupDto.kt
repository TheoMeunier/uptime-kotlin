package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.databases.dtos.ProbeStatusDTO

@RegisterForReflection
data class PublicStatusPageGroupDto(
    val name: String?,
    val items: List<ProbeStatusDTO>,
)
