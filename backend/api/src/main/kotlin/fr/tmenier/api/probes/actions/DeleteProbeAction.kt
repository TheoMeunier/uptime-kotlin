package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteProbeAction(
    private val probeRepository: ProbeRepository,
) {
    @Transactional
    fun execute(probeId: UUID) {
        if (!probeRepository.delete(probeId)) {
            throw NotFoundException("Probe not found")
        }
    }
}
