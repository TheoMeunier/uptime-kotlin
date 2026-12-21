package fr.tmenier.api.probes.actions

import fr.tmenier.api.settings.actions.PreviewLogRetentionAction
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.settings.dtos.LogRetentionPreviewDto
import fr.tmenier.databases.settings.model.LogRetention
import fr.tmenier.platform.web.BadRequestException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class PreviewProbeLogRetentionAction(
    private val probeRepository: ProbeRepository,
    private val previewLogRetention: PreviewLogRetentionAction,
) {
    fun execute(
        probeId: UUID,
        days: Int?,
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
