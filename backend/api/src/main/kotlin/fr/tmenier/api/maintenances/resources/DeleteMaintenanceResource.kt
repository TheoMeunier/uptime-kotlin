package fr.tmenier.api.maintenances.resources

import fr.tmenier.api.maintenances.actions.DeleteMaintenanceAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/maintenances/{maintenanceId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteMaintenanceResource(
    private val deleteMaintenanceAction: DeleteMaintenanceAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("maintenanceId") maintenanceId: UUID,
    ): Response {
        deleteMaintenanceAction.execute(maintenanceId)

        return Response.noContent().build()
    }
}
