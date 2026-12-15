package fr.tmenier.api.backup.sections

import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.model.BackupItemKind
import fr.tmenier.api.backup.restore.RestoreContext
import fr.tmenier.api.backup.services.RequestReader
import fr.tmenier.api.backup.support.JsonTrees
import fr.tmenier.api.tags.actions.SaveTagAction
import fr.tmenier.api.tags.requests.SaveTagRequest
import fr.tmenier.databases.tags.entities.TagEntity
import fr.tmenier.databases.tags.repositories.TagRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class TagBackupSection(
    override val requestReader: RequestReader,
    private val tagRepository: TagRepository,
    private val saveTagAction: SaveTagAction,
) : RequestBackupSection<SaveTagRequest>() {
    override val kind = BackupItemKind.TAG
    override val requestType = SaveTagRequest::class.java

    override fun backup(): List<ObjectNode> = tagRepository.getAll().map(::toItem)

    override fun existingKeys(): Map<String, UUID> = tagRepository.getAll().associate { it.name to it.id }

    override fun rules(
        request: SaveTagRequest,
        context: RestoreContext,
    ): List<String> = listOfNotNull(tagRepository.findByName(request.name)?.let { "A tag already has this name: ${it.name}" })

    override fun store(request: SaveTagRequest): UUID = saveTagAction.execute(request)

    private fun toItem(tag: TagEntity): ObjectNode =
        JsonTrees.factory.objectNode().apply {
            put(BackupSection.REF, tag.id.toString())
            put("name", tag.name)
            put("color", tag.color.name)
        }
}
