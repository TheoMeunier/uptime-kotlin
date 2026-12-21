package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.dtos.ProbeWithNotificationsIdsDTO
import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.logger
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ShowProbeForEditAction(
    private val probeRepository: ProbeRepository,
    private val encryptionService: EncryptionService,
    private val tagRepository: TagRepository,
) {
    fun execute(probeId: UUID): ProbeWithNotificationsIdsDTO {
        val probeEntity =
            probeRepository.findByIdWithNotificationsOrNull(probeId)
                ?: run {
                    logger.warn { "Probe edition requested for unknown probe $probeId" }
                    throw NotFoundException("Probe not found")
                }

        return ProbeMapper.toProbeWithNotificationsIdsDto(probeEntity, tagRepository.tagIdsByProbe()[probeId].orEmpty()) { content ->
            ProbeContentMapper.revealSecrets(content, encryptionService::decryptIfEncrypted)
        }
    }
}
