package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.actions.UpdateDefaultStatusPageAction
import fr.tmenier.api.settings.dtos.DefaultStatusPageSettingsDto
import fr.tmenier.api.settings.requests.UpdateDefaultStatusPageRequest
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/status-page")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateDefaultStatusPageResource(
    private val updateDefaultStatusPageAction: UpdateDefaultStatusPageAction,
) {
    @PUT
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun update(payload: UpdateDefaultStatusPageRequest): DefaultStatusPageSettingsDto = updateDefaultStatusPageAction.execute(payload.isPrivate)
}
