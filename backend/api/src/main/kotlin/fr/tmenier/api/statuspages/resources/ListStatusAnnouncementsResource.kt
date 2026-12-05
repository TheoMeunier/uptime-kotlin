package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.ListStatusAnnouncementAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/announcements")
@Produces(MediaType.APPLICATION_JSON)
class ListStatusAnnouncementsResource(
    private val listStatusAnnouncementAction: ListStatusAnnouncementAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun list(): Response = Response.ok(listStatusAnnouncementAction.execute()).build()
}
