package fr.tmenier.databases.maintenances.dtos

import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import java.time.Instant
import java.util.UUID

data class SaveMaintenanceWindowDto(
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
)
