package tmenier.fr.monitors.actions

import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import tmenier.fr.databases.repositories.ProbePushStateRepository
import tmenier.fr.monitors.services.ProbeLifecycleService
import java.util.UUID

@ApplicationScoped
class OnOffProbeMonitorAction(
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
