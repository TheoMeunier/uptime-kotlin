package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.ExportProbeLogsAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/logs/export")
class ExportProbeLogsResource(
    private val exportProbeLogsAction: ExportProbeLogsAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    @Produces("text/csv")
    fun exportProbeLogs(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        val csv = exportProbeLogsAction.execute(probeId)

        return Response
            .ok(csv)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"monitor-logs-$probeId.csv\"")
            .build()
    }
}
