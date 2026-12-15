package fr.tmenier.api.tags.actions

import fr.tmenier.api.tags.requests.SaveTagRequest
import fr.tmenier.databases.tags.dtos.SaveTagDto
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.web.ApiException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class SaveTagAction(
    private val tagRepository: TagRepository,
) {
    @Transactional
    fun execute(
        payload: SaveTagRequest,
        tagId: UUID? = null,
    ): UUID {
        val dto = SaveTagDto(id = tagId ?: UUID.randomUUID(), name = payload.name.trim(), color = payload.color)

        val holder = tagRepository.findByName(dto.name)
        if (holder != null && holder.id != dto.id) {
            throw ApiException(TAG_NAME_ALREADY_USED, "A tag already has this name.", Response.Status.CONFLICT)
        }

        if (tagId == null) {
            tagRepository.save(dto)
        } else if (!tagRepository.update(dto)) {
            throw NotFoundException("Tag not found")
        }
        payload.probeIds?.let { tagRepository.replaceProbes(dto.id, it) }

        return dto.id
    }

    companion object {
        const val TAG_NAME_ALREADY_USED = "TAG_NAME_ALREADY_USED"
    }
}
