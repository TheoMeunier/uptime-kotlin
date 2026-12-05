package fr.tmenier.api.probes.actions

import fr.tmenier.api.probes.services.ProbeLifecycleService
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class OnOffProbeAction(
    private val probeLifecycleService: ProbeLifecycleService,
    private val probePushStateRepository: ProbePushStateRepository,
) {
    @Transactional
    fun execute(
        probeId: UUID,
        enabled: Boolean,
    ) {
        if (!probeLifecycleService.switch(probeId, enabled)) throw NotFoundException(null)

        if (enabled) probePushStateRepository.rearm(probeId)
    }
}
