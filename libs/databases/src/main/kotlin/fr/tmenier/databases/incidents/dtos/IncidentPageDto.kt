package fr.tmenier.databases.incidents.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class IncidentPageDto(
    val items: List<IncidentDto>,
    val total: Long,
    val page: Int,
    val size: Int,
)
