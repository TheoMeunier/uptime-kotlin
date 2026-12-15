package fr.tmenier.databases.maintenances.dtos

import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import fr.tmenier.databases.probes.dtos.ProbeListDTO
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class MaintenanceWindowDto(
    val id: UUID,
    val title: String,
    val description: String?,
    val startsAt: Instant,
    val durationSeconds: Int,
    val recurrence: MaintenanceRecurrence,
    val recurrenceUntil: Instant?,
    val timezone: String,
    val active: Boolean,
    val isPublic: Boolean,
    val probes: List<ProbeListDTO>,
    val probeIds: List<UUID>,
    val tagIds: List<UUID>,
    val currentOccurrence: MaintenanceOccurrenceDto? = null,
    val nextOccurrence: MaintenanceOccurrenceDto? = null,
    val upcomingOccurrences: List<MaintenanceOccurrenceDto> = emptyList(),
    val createdAt: Instant,
    val updatedAt: Instant,
)
