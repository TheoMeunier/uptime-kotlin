package fr.tmenier.api.settings.resources

import fr.tmenier.api.settings.actions.PreviewLogRetentionAction
import fr.tmenier.databases.settings.dtos.LogRetentionPreviewDto
import fr.tmenier.databases.settings.model.LogRetention
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.web.BadRequestException
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType

@Path("/api/settings/retention/preview")
@Produces(MediaType.APPLICATION_JSON)
class PreviewLogRetentionResource(
    private val previewLogRetention: PreviewLogRetentionAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun preview(
        @QueryParam("days") days: Int?,
    ): LogRetentionPreviewDto {
        if (!LogRetention.isValidDefault(days)) {
            throw BadRequestException("days must be empty or between ${LogRetention.MIN_DAYS} and ${LogRetention.MAX_DAYS}")
        }

        return previewLogRetention.forInstanceDefault(days)
    }
}
