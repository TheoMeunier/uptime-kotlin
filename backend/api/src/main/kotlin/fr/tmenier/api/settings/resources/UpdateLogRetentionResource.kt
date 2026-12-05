package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.requests.UpdateLogRetentionRequest
import fr.tmenier.databases.settings.dtos.LogRetentionSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.logging.logger
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/retention")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateLogRetentionResource(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    @PUT
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun update(
        @Valid payload: UpdateLogRetentionRequest,
    ): LogRetentionSettingsDto {
        val settings = instanceSettingsRepository.updateLogRetentionDays(payload.logRetentionDays)
        logger.info { "Default probe log retention set to ${settings.logRetentionDays ?: "unlimited"} day(s)" }

        return LogRetentionSettingsDto(settings.logRetentionDays)
    }
}
