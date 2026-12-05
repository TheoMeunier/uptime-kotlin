package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.dtos.ProbeWithNotificationsIdsDTO
import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.NotFoundException
import java.util.UUID

@ApplicationScoped
class ShowProbeForEditAction(
    private val probeRepository: ProbeRepository,
    private val encryptionService: EncryptionService,
) {
    fun execute(probeId: UUID): ProbeWithNotificationsIdsDTO {
        val probeEntity =
            probeRepository.findByIdWithNotificationsOrNull(probeId)
                ?: run {
                    logger.warn { "Probe edition requested for unknown probe $probeId" }
                    throw NotFoundException("Probe not found")
                }

        return ProbeMapper.toProbeWithNotificationsIdsDto(probeEntity) { content ->
            ProbeContentMapper.revealSecrets(content, encryptionService::decryptIfEncrypted)
        }
    }
}
