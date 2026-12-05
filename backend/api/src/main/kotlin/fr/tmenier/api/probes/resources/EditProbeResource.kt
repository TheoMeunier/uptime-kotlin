package fr.tmenier.api.probes.resources

import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.logger
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/edit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class EditProbeResource(
    private val probeRepository: ProbeRepository,
    private val encryptionService: EncryptionService,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun edit(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        val probeEntity =
            probeRepository.findByIdWithNotificationsOrNull(probeId)
                ?: run {
                    logger.warn { "Probe edition requested for unknown probe $probeId" }
                    throw NotFoundException("Probe not found")
                }

        return Response
            .ok(
                ProbeMapper.toProbeWithNotificationsIdsDto(probeEntity) { content ->
                    ProbeContentMapper.revealSecrets(content, encryptionService::decryptIfEncrypted)
                },
            ).build()
    }
}
