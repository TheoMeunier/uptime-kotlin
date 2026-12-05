package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.EndStatusAnnouncementAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/announcements/{announcementId}/end")
@Produces(MediaType.APPLICATION_JSON)
class EndStatusAnnouncementResource(
    private val endStatusAnnouncementAction: EndStatusAnnouncementAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun end(
        @PathParam("announcementId") announcementId: UUID,
    ): Response = Response.ok(endStatusAnnouncementAction.execute(announcementId)).build()
}
