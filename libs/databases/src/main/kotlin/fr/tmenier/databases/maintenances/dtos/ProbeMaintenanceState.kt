package fr.tmenier.databases.maintenances.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class ProbeMaintenanceState(
    val current: ProbeMaintenanceDto? = null,
    val next: ProbeMaintenanceDto? = null,
)
