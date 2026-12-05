package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceDto
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class ProbeStatusDTO(
    val probe: ProbeListDTO,
    val monitors: List<ProbeMonitorDTO>,
    val uptimes: ProbeUptimeDTO? = null,
    val downSince: Instant? = null,
    val downDuration: String? = null,
    val maintenance: ProbeMaintenanceDto? = null,
    val nextMaintenance: ProbeMaintenanceDto? = null,
    val maintenanceDuration: String? = null,
)
