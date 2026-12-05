package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class StoreProbeMonitorLogDto(
    val runAt: Instant,
    val message: String,
    val status: ProbeMonitorLogStatus,
    val responseTime: Long,
    val probe: ProbeDTO,
    val checkTaskId: UUID? = null,
    val underMaintenance: Boolean = false,
)
