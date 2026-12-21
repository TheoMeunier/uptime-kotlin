package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.model.ImmediateCheckOutcome
import fr.tmenier.databases.probes.repositories.ProbeCheckTaskRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class CheckProbeNowAction(
    private val probeRepository: ProbeRepository,
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
) {
    fun execute(probeId: UUID): ImmediateCheckOutcome {
        probeRepository.findByIdOrNull(probeId) ?: throw NotFoundException("Probe not found")

        return probeCheckTaskRepository.requestImmediateCheck(probeId)
    }
}
