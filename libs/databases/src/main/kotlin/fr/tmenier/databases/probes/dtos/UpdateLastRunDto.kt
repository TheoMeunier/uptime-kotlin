package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class UpdateLastRunDto(
    val id: UUID,
    val status: ProbeMonitorLogStatus?,
    val lastRun: Instant,
)
