package fr.tmenier.databases.incidents.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class IncidentPeriodDto(
    val id: UUID,
    val startedAt: Instant,
    val endedAt: Instant?,
)
