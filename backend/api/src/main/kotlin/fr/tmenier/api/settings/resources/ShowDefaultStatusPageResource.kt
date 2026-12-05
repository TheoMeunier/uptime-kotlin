package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.dtos.DefaultStatusPageSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/status-page")
@Produces(MediaType.APPLICATION_JSON)
class ShowDefaultStatusPageResource(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun show(): DefaultStatusPageSettingsDto = DefaultStatusPageSettingsDto(instanceSettingsRepository.isDefaultStatusPagePrivate())
}
