package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.SaveStatusAnnouncementAction
import fr.tmenier.api.statuspages.requests.SaveStatusAnnouncementRequest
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

@Path("/api/announcements/{announcementId}/update")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateStatusAnnouncementResource(
    private val saveStatusAnnouncementAction: SaveStatusAnnouncementAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun update(
        @PathParam("announcementId") announcementId: UUID,
        @Valid payload: SaveStatusAnnouncementRequest,
    ): Response = Response.ok(mapOf("id" to saveStatusAnnouncementAction.execute(payload, announcementId))).build()
}
