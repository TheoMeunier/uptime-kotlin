package tmenier.fr.notifications.resources

import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.logging.logger
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import tmenier.fr.databases.repositories.NotificationRepository
import java.util.UUID

@Path("/api/notifications/{id}/remove")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class RemoveNotification(
    private val notificationRepository: NotificationRepository,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun remove(
        @PathParam("id") id: UUID,
    ): Response {
        try {
            notificationRepository.delete(id)

            return Response.status(Response.Status.NO_CONTENT).build()
        } catch (e: Exception) {
            logger.error(e) { "Failed to remove notification ${e.message}" }
            return Response.serverError().build()
        }
    }
}
