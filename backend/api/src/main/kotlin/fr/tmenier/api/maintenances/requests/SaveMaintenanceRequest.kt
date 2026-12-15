package fr.tmenier.api.maintenances.requests

import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@RegisterForReflection
class SaveMaintenanceRequest {
    @field:NotBlank(message = "Title is required")
    @field:Size(max = 255, message = "Title must be at most 255 characters")
    lateinit var title: String

    var description: String? = null

    @field:NotNull(message = "Start date is required")
    lateinit var startsAt: Instant

    @field:Min(value = 60, message = "Duration must be at least 60 seconds")
    var durationSeconds: Int = 0

    @field:NotNull(message = "Recurrence is required")
    var recurrence: MaintenanceRecurrence = MaintenanceRecurrence.ONCE

    var recurrenceUntil: Instant? = null

    @field:NotBlank(message = "Timezone is required")
    var timezone: String = "UTC"

    var active: Boolean = true

    var isPublic: Boolean = true

    var probeIds: List<UUID> = emptyList()

    var tagIds: List<UUID>? = null
}
