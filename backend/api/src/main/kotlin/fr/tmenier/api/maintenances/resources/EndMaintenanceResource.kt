package fr.tmenier.api.maintenances.resources

import fr.tmenier.api.maintenances.actions.EndMaintenanceAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/maintenances/{maintenanceId}/end")
@Produces(MediaType.APPLICATION_JSON)
class EndMaintenanceResource(
    private val endMaintenanceAction: EndMaintenanceAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun end(
        @PathParam("maintenanceId") maintenanceId: UUID,
    ): Response {
        val ended = endMaintenanceAction.execute(maintenanceId)

        return Response.ok(mapOf("ended" to ended)).build()
    }
}
