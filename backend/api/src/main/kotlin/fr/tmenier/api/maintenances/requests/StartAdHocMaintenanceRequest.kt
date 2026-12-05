package fr.tmenier.api.maintenances.requests

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Min

@RegisterForReflection
class StartAdHocMaintenanceRequest {
    @field:Min(value = 1, message = "Duration must be at least 1 minute")
    var durationMinutes: Int = 60

    var title: String? = null
}
