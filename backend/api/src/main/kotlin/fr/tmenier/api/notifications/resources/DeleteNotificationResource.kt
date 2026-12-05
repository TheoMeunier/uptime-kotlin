package fr.tmenier.api.notifications.resources

import fr.tmenier.api.notifications.actions.DeleteNotificationAction
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.logging.logger
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/notifications/{id}/remove")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class DeleteNotificationResource(
    private val deleteNotificationAction: DeleteNotificationAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("id") id: UUID,
    ): Response {
        try {
            deleteNotificationAction.execute(id)

            return Response.status(Response.Status.NO_CONTENT).build()
        } catch (e: Exception) {
            logger.error(e) { "Failed to remove notification ${e.message}" }
            return Response.serverError().build()
        }
    }
}
