package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.NotFoundException
import java.util.UUID

@ApplicationScoped
class PurgeProbeLogsAction(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
) {
    @Transactional
    fun execute(probeId: UUID) {
        if (probeRepository.findByIdOrNull(probeId) == null) {
            throw NotFoundException("Probe not found")
        }

        probeMonitorRepository.deleteByProbe(probeId)
    }
}
