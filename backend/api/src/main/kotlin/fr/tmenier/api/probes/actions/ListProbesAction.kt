package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.dtos.ProbeListDTO
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListProbesAction(
    private val probeRepository: ProbeRepository,
) {
    fun execute(): List<ProbeListDTO> = probeRepository.getAll().map { ProbeMapper.toProbeListDto(it) }
}
