package fr.tmenier.api.backup.sections

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.restore.RestoreContext
import fr.tmenier.api.backup.services.RequestReader
import fr.tmenier.api.backup.support.JsonTrees
import fr.tmenier.api.maintenances.actions.SaveMaintenanceAction
import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.databases.maintenances.entities.MaintenanceWindowEntity
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.enums.backup.BackupItemKind
import java.util.UUID

@ApplicationScoped
class MaintenanceBackupSection(
    override val requestReader: RequestReader,
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
    private val saveMaintenanceAction: SaveMaintenanceAction,
) : RequestBackupSection<SaveMaintenanceRequest>() {
    override val kind = BackupItemKind.MAINTENANCE
    override val requestType = SaveMaintenanceRequest::class.java
    override val references = listOf(ReferenceField("probes", "probe_ids", BackupItemKind.PROBE))

    override fun backup(): List<ObjectNode> = maintenanceWindowRepository.getAll().sortedBy { it.startsAt }.map(::toItem)

    override fun existingKeys(): Map<String, UUID> = maintenanceWindowRepository.getAll().associate { it.title to it.id }

    override fun rules(
        request: SaveMaintenanceRequest,
        context: RestoreContext,
    ): List<String> = listOfNotNull(violationOf { saveMaintenanceAction.validate(request) })

    override fun store(request: SaveMaintenanceRequest): UUID = saveMaintenanceAction.execute(request)

    private fun toItem(window: MaintenanceWindowEntity): ObjectNode =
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
        }
}
