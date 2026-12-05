package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.dtos.DefaultStatusPageSettingsDto
import fr.tmenier.api.settings.requests.UpdateDefaultStatusPageRequest
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.logging.logger
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/status-page")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateDefaultStatusPageResource(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    @PUT
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun update(payload: UpdateDefaultStatusPageRequest): DefaultStatusPageSettingsDto {
        val settings = instanceSettingsRepository.updateDefaultStatusPagePrivate(payload.isPrivate)
        logger.info { "Default status page set to ${if (settings.defaultStatusPagePrivate) "private" else "public"}" }

        return DefaultStatusPageSettingsDto(settings.defaultStatusPagePrivate)
    }
}
