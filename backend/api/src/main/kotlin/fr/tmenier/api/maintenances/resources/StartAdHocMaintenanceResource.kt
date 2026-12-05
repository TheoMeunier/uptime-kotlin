package fr.tmenier.api.maintenances.resources

import fr.tmenier.api.maintenances.actions.StartAdHocMaintenanceAction
import fr.tmenier.api.maintenances.requests.StartAdHocMaintenanceRequest
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/maintenance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class StartAdHocMaintenanceResource(
    private val startAdHocMaintenanceAction: StartAdHocMaintenanceAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun start(
        @PathParam("probeId") probeId: UUID,
        @Valid payload: StartAdHocMaintenanceRequest,
    ): Response = Response.ok(mapOf("id" to startAdHocMaintenanceAction.execute(probeId, payload))).build()
}
