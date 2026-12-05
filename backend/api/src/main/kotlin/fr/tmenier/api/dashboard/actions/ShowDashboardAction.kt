package fr.tmenier.api.dashboard.actions

import fr.tmenier.databases.dashboard.repositories.DashboardRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ShowDashboardAction(
    private val dashboardRepository: DashboardRepository,
) {
    fun execute(): Map<String, Any> {
        val summary = dashboardRepository.getMonitorsSummary()
        val metricsLastDay = dashboardRepository.get24hResponseMetrics()
        val getLatencySparkline = dashboardRepository.getLatencySparkline()
        val getIncidentBar = dashboardRepository.getIncidentBars()
        val getCheckSparkLine = dashboardRepository.getChecksSparkline()
        val recentEvents = dashboardRepository.getRecentEvents()

        return mapOf(
            "summary" to summary,
            "metrics_last_days" to metricsLastDay,
            "latency_spark_line" to getLatencySparkline,
            "incident_bar" to getIncidentBar,
            "check_spark_line" to getCheckSparkLine,
            "recent_events" to recentEvents,
        )
    }
}
