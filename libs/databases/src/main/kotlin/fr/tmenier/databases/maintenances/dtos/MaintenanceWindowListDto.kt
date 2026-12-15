package fr.tmenier.databases.maintenances.dtos

import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class MaintenanceWindowListDto(
    val id: UUID,
    val title: String,
    val recurrence: MaintenanceRecurrence,
    val durationSeconds: Int,
    val timezone: String,
    val active: Boolean,
    val isPublic: Boolean,
    val probeCount: Int,
    val tagIds: List<UUID>,
    val currentOccurrence: MaintenanceOccurrenceDto? = null,
    val nextOccurrence: MaintenanceOccurrenceDto? = null,
)
