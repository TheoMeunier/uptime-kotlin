package fr.tmenier.databases.dashboard.dtos

import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.model.IncidentEventType
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class IncidentEventDto(
    val incidentId: UUID,
    val probeId: UUID,
    val probeName: String,
    val type: IncidentEventType,
    val at: Instant,
    val message: String,
    val ongoing: Boolean,
    val durationSeconds: Long?,
    val closedReason: IncidentClosedReason?,
)
