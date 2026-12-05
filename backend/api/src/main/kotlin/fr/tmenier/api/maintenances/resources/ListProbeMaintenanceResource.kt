package fr.tmenier.api.maintenances.resources

import fr.tmenier.api.maintenances.actions.ListMaintenanceAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/maintenances")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ListProbeMaintenanceResource(
    private val listMaintenanceAction: ListMaintenanceAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun list(
        @PathParam("probeId") probeId: UUID,
    ): Response = Response.ok(listMaintenanceAction.byProbe(probeId)).build()
}
