package fr.tmenier.api.probes.resources

import fr.tmenier.databases.probes.entities.ProbeMonitorLogEntity
import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.csv.CsvCell
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/logs/export")
class ExportProbeLogsResource(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    @Produces("text/csv")
    fun exportProbeLogs(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        if (probeRepository.findByIdOrNull(probeId) == null) {
            throw NotFoundException("Probe not found")
        }

        val csv = buildCsv(probeMonitorRepository.findByProbe(probeId))

        return Response
            .ok(csv)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"monitor-logs-$probeId.csv\"")
            .build()
    }

    private fun buildCsv(logs: List<ProbeMonitorLogEntity>): String {
        val rows =
            logs.map { log ->
                listOf(
                    log.id.toString(),
                    log.status.name,
                    log.responseTime.toString(),
                    CsvCell.text(log.message),
                    log.runAt.toString(),
                )
            }

        return (listOf(listOf("id", "status", "response_time_ms", "message", "run_at")) + rows)
            .joinToString("\n") { row -> row.joinToString(",") }
    }
}
