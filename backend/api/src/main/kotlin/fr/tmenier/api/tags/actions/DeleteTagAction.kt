package fr.tmenier.api.tags.actions

import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.web.ApiException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class DeleteTagAction(
    private val tagRepository: TagRepository,
) {
    @Transactional
    fun execute(tagId: UUID) {
        val users = tagRepository.maintenanceTitlesByTag()[tagId].orEmpty() + tagRepository.notificationNamesByTag()[tagId].orEmpty()
        if (users.isNotEmpty()) {
            throw ApiException(TAG_IN_USE, "This tag is still targeted by: ${users.joinToString(", ")}.", Response.Status.CONFLICT)
        }

        if (!tagRepository.delete(tagId)) throw NotFoundException("Tag not found")
    }

    companion object {
        const val TAG_IN_USE = "TAG_IN_USE"
    }
}
