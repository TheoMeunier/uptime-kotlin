package fr.tmenier.databases.dashboard.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class ResponseMetrics24h(
    val avgResponseTimeMs: Double,
    val countChecks24h: Long,
)
