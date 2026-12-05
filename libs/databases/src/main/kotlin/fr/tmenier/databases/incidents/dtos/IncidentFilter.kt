package fr.tmenier.databases.incidents.dtos

import fr.tmenier.databases.incidents.model.IncidentState
import java.time.Instant
import java.util.UUID

data class IncidentFilter(
    val state: IncidentState? = null,
    val probeId: UUID? = null,
    val from: Instant? = null,
    val to: Instant? = null,
)
