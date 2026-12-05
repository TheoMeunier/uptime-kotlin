package fr.tmenier.api.notifications.resources

import fr.tmenier.api.notifications.actions.ListNotificationSettingsAction
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.security.identity.SecurityIdentity
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/notifications/settings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ListSettingNotificationResource(
    private val listNotificationSettingsAction: ListNotificationSettingsAction,
    private val identity: SecurityIdentity,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun listSettings(): Response {
        val revealWebhookUrls = identity.hasRole(UserRole.ADMIN_ROLE)
        val notifications = listNotificationSettingsAction.execute(revealWebhookUrls)

        return Response.ok(notifications).build()
    }
}
