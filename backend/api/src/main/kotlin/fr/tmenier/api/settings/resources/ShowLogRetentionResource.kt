package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.actions.ShowLogRetentionAction
import fr.tmenier.databases.settings.dtos.LogRetentionSettingsDto
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/retention")
@Produces(MediaType.APPLICATION_JSON)
class ShowLogRetentionResource(
    private val showLogRetentionAction: ShowLogRetentionAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun show(): LogRetentionSettingsDto = showLogRetentionAction.execute()
}
