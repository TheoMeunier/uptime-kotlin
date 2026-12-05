package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.DeleteStatusAnnouncementAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/announcements/{announcementId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteStatusAnnouncementResource(
    private val deleteStatusAnnouncementAction: DeleteStatusAnnouncementAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("announcementId") announcementId: UUID,
    ): Response {
        deleteStatusAnnouncementAction.execute(announcementId)

        return Response.noContent().build()
    }
}
