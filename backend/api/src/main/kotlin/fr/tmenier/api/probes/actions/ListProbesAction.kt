package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.dtos.ProbeListDTO
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ListProbesAction(
    private val probeRepository: ProbeRepository,
    private val tagRepository: TagRepository,
) {
    fun execute(): List<ProbeListDTO> {
        val tagIds = tagRepository.tagIdsByProbe()

        return probeRepository.getAll().map { ProbeMapper.toProbeListDto(it, tagIds[it.id].orEmpty()) }
    }
}
