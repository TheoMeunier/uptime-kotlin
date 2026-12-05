package fr.tmenier.api.dashboard.actions

import fr.tmenier.api.dashboard.responses.DashboardResponse
import fr.tmenier.databases.dashboard.repositories.DashboardRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ShowDashboardAction(
    private val dashboardRepository: DashboardRepository,
) {
    fun execute(): DashboardResponse {
        val activity = dashboardRepository.getLast24hActivity()

        return DashboardResponse(
            summary = dashboardRepository.getMonitorsSummary(),
            metricsLastDays = activity.responseMetrics(),
            latencySparkLine = activity.latencySparkline(),
            incidentBar = activity.incidentBars(),
            checkSparkLine = activity.checksSparkline(),
            recentEvents = dashboardRepository.getRecentEvents(),
        )
    }
}
