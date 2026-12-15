package fr.tmenier.api.tags.actions

import fr.tmenier.databases.tags.dtos.TagDto
import fr.tmenier.databases.tags.repositories.TagRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

@ApplicationScoped
class ListTagsAction(
    private val tagRepository: TagRepository,
) {
    @Transactional
    fun execute(): List<TagDto> {
        val probes = tagRepository.probeIdsByTag()
        val maintenances = tagRepository.maintenanceTitlesByTag()
        val notifications = tagRepository.notificationNamesByTag()

        return tagRepository.getAll().map { tag ->
            TagDto(
                id = tag.id,
                name = tag.name,
                color = tag.color,
                probeIds = probes[tag.id].orEmpty(),
                maintenances = maintenances[tag.id].orEmpty(),
                notifications = notifications[tag.id].orEmpty(),
            )
        }
    }
}
