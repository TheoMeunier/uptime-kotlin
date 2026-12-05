package fr.tmenier.databases.incidents.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class IncidentSummaryDto(
    val from: Instant,
    val to: Instant,
    val count: Long,
    val ongoing: Long,
    val totalDowntimeSeconds: Long,
    val mttrSeconds: Long?,
    val longest: IncidentDto?,
)
