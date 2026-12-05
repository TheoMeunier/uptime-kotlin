package fr.tmenier.api.notifications.resources

import fr.tmenier.api.notifications.actions.SaveNotificationAction
import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.requests.OnCreate
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.validation.groups.ConvertGroup
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/notifications/new")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class CreateNotificationResource(
    private val saveNotificationAction: SaveNotificationAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun create(
        @Valid @ConvertGroup(to = OnCreate::class) payload: BaseSaveNotificationRequest,
    ): Response {
        val id = saveNotificationAction.execute(payload)

        return Response.ok(mapOf("id" to id)).build()
    }
}
