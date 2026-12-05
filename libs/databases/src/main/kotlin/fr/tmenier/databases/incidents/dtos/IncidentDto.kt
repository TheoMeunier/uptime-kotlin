package fr.tmenier.databases.incidents.dtos

import fr.tmenier.databases.incidents.model.IncidentClosedReason
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class IncidentDto(
    val id: UUID,
    val probeId: UUID,
    val probeName: String,
    val startedAt: Instant,
    val confirmedAt: Instant,
    val endedAt: Instant?,
    val durationSeconds: Long?,
    val openingMessage: String,
    val closedReason: IncidentClosedReason?,
    val acknowledgedAt: Instant? = null,
    val note: String? = null,
    val noteUpdatedAt: Instant? = null,
)
