package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.StatusPageUptimePeriod
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class PublicStatusUptimeDto(
    val period: StatusPageUptimePeriod,
    val timezone: String,
    val probes: List<ProbeUptimeBarDto>,
)
