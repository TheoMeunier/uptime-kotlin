package fr.tmenier.api.notifications.resources

import fr.tmenier.api.notifications.actions.SaveNotificationAction
import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.requests.OnUpdate
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.validation.groups.ConvertGroup
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/notifications/{id}/update")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateNotificationResource(
    private val saveNotificationAction: SaveNotificationAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun update(
        @PathParam("id") id: UUID,
        @Valid @ConvertGroup(to = OnUpdate::class) payload: BaseSaveNotificationRequest,
    ): Response {
        saveNotificationAction.execute(payload, id)

        return Response.ok().build()
    }
}
