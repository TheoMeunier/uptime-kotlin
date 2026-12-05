package fr.tmenier.api.dashboard.resources

import fr.tmenier.databases.dashboard.repositories.DashboardRepository
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/dashboard/stats")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class DashboardResource(
    private val dashboardRepository: DashboardRepository,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun stats(): Response {
        val summary = dashboardRepository.getMonitorsSummary()
        val metricsLastDay = dashboardRepository.get24hResponseMetrics()
        val getLatencySparkline = dashboardRepository.getLatencySparkline()
        val getIncidentBar = dashboardRepository.getIncidentBars()
        val getCheckSparkLine = dashboardRepository.getChecksSparkline()
        val recentEvents = dashboardRepository.getRecentEvents()

        val result =
            mapOf(
                "summary" to summary,
                "metrics_last_days" to metricsLastDay,
                "latency_spark_line" to getLatencySparkline,
                "incident_bar" to getIncidentBar,
                "check_spark_line" to getCheckSparkLine,
                "recent_events" to recentEvents,
            )

        return Response.ok(result).build()
    }
}
