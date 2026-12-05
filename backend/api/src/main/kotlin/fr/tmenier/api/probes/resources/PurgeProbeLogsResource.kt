package fr.tmenier.api.probes.resources

import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.ws.rs.NotFoundException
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
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun purgeProbeLogs(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        if (probeRepository.findByIdOrNull(probeId) == null) {
            throw NotFoundException("Probe not found")
        }

        probeMonitorRepository.deleteByProbe(probeId)

        return Response.noContent().build()
    }
}
