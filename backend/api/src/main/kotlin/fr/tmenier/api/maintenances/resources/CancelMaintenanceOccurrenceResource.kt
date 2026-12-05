package fr.tmenier.api.maintenances.resources

import fr.tmenier.api.maintenances.actions.CancelMaintenanceOccurrenceAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/maintenances/occurrences/{occurrenceId}/cancel")
@Produces(MediaType.APPLICATION_JSON)
class CancelMaintenanceOccurrenceResource(
    private val cancelMaintenanceOccurrenceAction: CancelMaintenanceOccurrenceAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun cancel(
        @PathParam("occurrenceId") occurrenceId: UUID,
    ): Response {
        cancelMaintenanceOccurrenceAction.execute(occurrenceId)

        return Response.noContent().build()
    }
}
