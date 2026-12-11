package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.incidents.dtos.IncidentPeriodDto
import fr.tmenier.databases.maintenances.dtos.MaintenanceOccurrenceDto
import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceDto
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class ProbeShowDTO(
    val probe: ProbeDTO,
    val monitors: List<ProbeMonitorDTO>,
    val uptimes: ProbeUptimeDTO? = null,
    val maintenance: ProbeMaintenanceDto? = null,
    val nextMaintenance: ProbeMaintenanceDto? = null,
    val maintenancePeriods: List<MaintenanceOccurrenceDto> = emptyList(),
    val incidentPeriods: List<IncidentPeriodDto> = emptyList(),
    val push: ProbePushDTO? = null,
    val responseTimes: ProbeResponseTimesDTO? = null,
)
