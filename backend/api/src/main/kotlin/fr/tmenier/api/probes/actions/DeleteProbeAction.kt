package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.repositories.ProbeRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteProbeAction(
    private val probeRepository: ProbeRepository,
) {
    @Transactional
    fun execute(probeId: UUID) {
        probeRepository.delete(probeId)
    }
}
