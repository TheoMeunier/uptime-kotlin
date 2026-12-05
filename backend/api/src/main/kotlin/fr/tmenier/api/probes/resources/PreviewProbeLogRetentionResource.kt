package fr.tmenier.api.probes.resources

import fr.tmenier.api.settings.actions.PreviewLogRetentionAction
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.settings.dtos.LogRetentionPreviewDto
import fr.tmenier.databases.settings.model.LogRetention
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/api/probes/{probeId}/logs/retention-preview")
@Produces(MediaType.APPLICATION_JSON)
class PreviewProbeLogRetentionResource(
    private val probeRepository: ProbeRepository,
    private val previewLogRetention: PreviewLogRetentionAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun preview(
        @PathParam("probeId") probeId: UUID,
        @QueryParam("days") days: Int?,
    ): LogRetentionPreviewDto {
        if (probeRepository.findByIdOrNull(probeId) == null) {
            throw NotFoundException("Probe not found")
        }
        if (!LogRetention.isValidOverride(days)) {
            throw BadRequestException("days must be empty, 0 or between ${LogRetention.MIN_DAYS} and ${LogRetention.MAX_DAYS}")
        }

        return previewLogRetention.forProbe(probeId, days)
    }
}
