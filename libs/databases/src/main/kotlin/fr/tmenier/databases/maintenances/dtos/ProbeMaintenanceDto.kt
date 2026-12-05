package fr.tmenier.databases.maintenances.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ProbeMaintenanceDto(
    val id: UUID,
    val windowId: UUID,
    val title: String,
    val startsAt: Instant,
    val endsAt: Instant,
)
