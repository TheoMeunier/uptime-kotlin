package fr.tmenier.api.backup.sections

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.model.BackupItemKind
import fr.tmenier.api.backup.restore.RestoreContext
import fr.tmenier.api.backup.services.RequestReader
import fr.tmenier.api.backup.support.JsonTrees
import fr.tmenier.api.maintenances.actions.SaveMaintenanceAction
import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.databases.maintenances.entities.MaintenanceWindowEntity
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class MaintenanceBackupSection(
    override val requestReader: RequestReader,
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
    private val tagRepository: TagRepository,
    private val saveMaintenanceAction: SaveMaintenanceAction,
) : RequestBackupSection<SaveMaintenanceRequest>() {
    override val kind = BackupItemKind.MAINTENANCE
    override val requestType = SaveMaintenanceRequest::class.java
    override val references =
        listOf(
            ReferenceField("probes", "probe_ids", BackupItemKind.PROBE),
            ReferenceField("tags", "tag_ids", BackupItemKind.TAG),
        )

    override fun backup(): List<ObjectNode> {
        val tagIds = tagRepository.tagIdsByMaintenance()

        return maintenanceWindowRepository.getAll().sortedBy { it.startsAt }.map { toItem(it, tagIds[it.id].orEmpty()) }
    }

    override fun existingKeys(): Map<String, UUID> = maintenanceWindowRepository.getAll().associate { it.title to it.id }

    override fun rules(
        request: SaveMaintenanceRequest,
        context: RestoreContext,
    ): List<String> = listOfNotNull(violationOf { saveMaintenanceAction.validate(request) })

    override fun store(request: SaveMaintenanceRequest): UUID = saveMaintenanceAction.execute(request)

    private fun toItem(
        window: MaintenanceWindowEntity,
        tagIds: List<UUID>,
    ): ObjectNode =
        JsonTrees.factory.objectNode().apply {
            put(BackupSection.REF, window.id.toString())
            put("title", window.title)
            put("description", window.description)
            put("starts_at", window.startsAt.toString())
            put("duration_seconds", window.durationSeconds)
            put("recurrence", window.recurrence.name)
            put("recurrence_until", window.recurrenceUntil?.toString())
            put("timezone", window.timezone)
            put("active", window.active)
            put("is_public", window.isPublic)
            set<JsonNode>("probes", JsonTrees.array(window.probes.map { it.id.toString() }.sorted()))
            set<JsonNode>("tags", JsonTrees.array(tagIds.map(UUID::toString).sorted()))
        }
}
