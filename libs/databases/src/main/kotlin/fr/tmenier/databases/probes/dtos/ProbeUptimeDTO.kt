package fr.tmenier.databases.probes.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class ProbeUptimeDTO(
    val h24: Double,
    val d7: Double,
    val d30: Double,
)
