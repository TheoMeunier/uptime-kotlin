package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.DeleteStatusPageAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/status-pages/{statusPageId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteStatusPageResource(
    private val deleteStatusPageAction: DeleteStatusPageAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("statusPageId") statusPageId: UUID,
    ): Response {
        deleteStatusPageAction.execute(statusPageId)

        return Response.noContent().build()
    }
}
