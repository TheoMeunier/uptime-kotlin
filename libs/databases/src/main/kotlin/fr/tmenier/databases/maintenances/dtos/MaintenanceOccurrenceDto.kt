package fr.tmenier.databases.maintenances.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class MaintenanceOccurrenceDto(
    val id: UUID,
    val startsAt: Instant,
    val endsAt: Instant,
    val cancelled: Boolean,
)
