package fr.tmenier.api.dashboard.resources

import fr.tmenier.api.dashboard.actions.ShowDashboardAction
import fr.tmenier.api.dashboard.responses.DashboardResponse
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/dashboard/stats")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class DashboardResource(
    private val showDashboardAction: ShowDashboardAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun stats(): DashboardResponse = showDashboardAction.execute()
}
