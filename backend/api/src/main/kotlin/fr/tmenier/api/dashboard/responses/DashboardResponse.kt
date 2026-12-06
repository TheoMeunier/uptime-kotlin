package fr.tmenier.api.dashboard.responses

import fr.tmenier.databases.dashboard.dtos.IncidentBar
import fr.tmenier.databases.dashboard.dtos.IncidentEventDto
import fr.tmenier.databases.dashboard.dtos.MonitorSummary
import fr.tmenier.databases.dashboard.dtos.ResponseMetrics24h
import fr.tmenier.databases.dashboard.dtos.SparklinePoint

data class DashboardResponse(
    val summary: MonitorSummary,
    val metricsLastDays: ResponseMetrics24h,
    val latencySparkLine: List<SparklinePoint>,
    val incidentBar: List<IncidentBar>,
    val checkSparkLine: List<SparklinePoint>,
    val recentEvents: List<IncidentEventDto>,
)
