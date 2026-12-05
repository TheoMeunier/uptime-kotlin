package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.actions.UpdateLogRetentionAction
import fr.tmenier.api.settings.requests.UpdateLogRetentionRequest
import fr.tmenier.databases.settings.dtos.LogRetentionSettingsDto
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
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
    private val updateLogRetentionAction: UpdateLogRetentionAction,
) {
    @PUT
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun update(
        @Valid payload: UpdateLogRetentionRequest,
    ): LogRetentionSettingsDto = updateLogRetentionAction.execute(payload.logRetentionDays)
}
