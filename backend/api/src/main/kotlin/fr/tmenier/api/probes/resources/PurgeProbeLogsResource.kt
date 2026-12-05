package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.PurgeProbeLogsAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/logs/purge")
@Produces(MediaType.APPLICATION_JSON)
class PurgeProbeLogsResource(
    private val purgeProbeLogsAction: PurgeProbeLogsAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun purgeProbeLogs(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        purgeProbeLogsAction.execute(probeId)

        return Response.noContent().build()
    }
}
