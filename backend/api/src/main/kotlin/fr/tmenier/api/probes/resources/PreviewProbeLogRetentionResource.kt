package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.PreviewProbeLogRetentionAction
import fr.tmenier.databases.settings.dtos.LogRetentionPreviewDto
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/api/probes/{probeId}/logs/retention-preview")
@Produces(MediaType.APPLICATION_JSON)
class PreviewProbeLogRetentionResource(
    private val previewProbeLogRetentionAction: PreviewProbeLogRetentionAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun preview(
        @PathParam("probeId") probeId: UUID,
        @QueryParam("days") days: Int?,
    ): LogRetentionPreviewDto {
        return previewProbeLogRetentionAction.execute(probeId, days)
    }
}
