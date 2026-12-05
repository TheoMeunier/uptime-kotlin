package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceState
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ProbeStatusMetrics(
    val probeId: UUID,
    val uptimes: ProbeUptimeDTO,
    val lastSuccessAt: Instant?,
    val maintenance: ProbeMaintenanceState? = null,
    val maintenanceSeconds: Long = 0L,
)
