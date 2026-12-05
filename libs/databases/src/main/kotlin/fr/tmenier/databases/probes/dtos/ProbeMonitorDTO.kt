package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ProbeMonitorDTO(
    val id: UUID,
    val status: ProbeMonitorLogStatus,
    val responseTime: Long,
    val message: String,
    val runAt: Instant,
    val underMaintenance: Boolean = false,
)
