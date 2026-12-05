package fr.tmenier.databases.dashboard.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class MonitorSummary(
    val totalMonitors: Long,
    val totalMonitorsSuccess: Long,
    val totalMonitorsFailures: Long,
    val avgUptimePercent: Double,
)
