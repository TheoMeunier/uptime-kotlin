package fr.tmenier.api.backup.sections

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.dtos.RestoreIssue
import fr.tmenier.api.backup.model.BackupItemKind
import fr.tmenier.api.backup.model.RestoreIssueCode
import fr.tmenier.api.backup.restore.RestoreContext
import fr.tmenier.api.backup.services.RequestReader
import fr.tmenier.api.backup.support.JsonTrees
import fr.tmenier.api.backup.support.JsonTrees.isAbsent
import fr.tmenier.api.probes.actions.SaveProbeAction
import fr.tmenier.api.probes.requests.BaseSaveProbeRequest
import fr.tmenier.api.probes.requests.OnCreate
import fr.tmenier.api.probes.services.ResolveProbeContentService
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.repositories.ProbeRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ProbeBackupSection(
    override val requestReader: RequestReader,
    private val probeRepository: ProbeRepository,
    private val notificationRepository: NotificationRepository,
    private val saveProbeAction: SaveProbeAction,
    private val contentService: ResolveProbeContentService,
    private val objectMapper: ObjectMapper,
) : RequestBackupSection<BaseSaveProbeRequest>() {
    override val kind = BackupItemKind.PROBE
    override val requestType = BaseSaveProbeRequest::class.java
    override val validationGroups: Array<Class<*>> = arrayOf(OnCreate::class.java)
    override val references = listOf(ReferenceField("notifications", "notifications", BackupItemKind.NOTIFICATION))

    override fun backup(): List<ObjectNode> = probeRepository.getAll().map(::toItem)

    override fun existingKeys(): Map<String, UUID> = probeRepository.getAll().associate { it.name to it.id }

    override fun rules(
        request: BaseSaveProbeRequest,
        context: RestoreContext,
    ): List<String> =
        listOfNotNull(
            NOTIFICATION_REQUIRED.takeIf { request.notifications.isEmpty() && !hasDefaultNotification(context) },
            violationOf { contentService.resolve(request) },
        )

    override fun notes(request: BaseSaveProbeRequest): List<RestoreIssue> =
        if (request.protocol == ProbeProtocol.PUSH) listOf(RestoreIssue(RestoreIssueCode.PUSH_URL_REGENERATED)) else emptyList()

    override fun store(request: BaseSaveProbeRequest): UUID = saveProbeAction.execute(request)

    private fun hasDefaultNotification(context: RestoreContext): Boolean =
        notificationRepository.hasDefault() ||
            context.accepted(BackupItemKind.NOTIFICATION).any { it.path("is_default").asBoolean(false) }

    private fun toItem(probe: ProbeEntity): ObjectNode {
        val item = JsonTrees.factory.objectNode()
        item.put(BackupSection.REF, probe.id.toString())
        item.put("name", probe.name)
        item.set<JsonNode>("protocol", objectMapper.valueToTree(probe.protocol))
        probe.description?.takeIf(String::isNotBlank)?.let { item.put("description", it) }
        item.put("enabled", probe.enabled)
        item.put("timeout", probe.timeout)
        if (probe.protocol != ProbeProtocol.PUSH) {
            item.put("interval", probe.interval)
            item.put("interval_retry", probe.intervalRetry)
            item.put("retry", probe.retry)
        }
        item.put("alert_repeat_seconds", probe.alertRepeatSeconds)
        item.put("log_retention_days", probe.logRetentionDays)
        item.set<JsonNode>("notifications", JsonTrees.array(probe.notifications.map { it.id.toString() }.sorted()))

        JsonTrees.mergeMissing(item, requestContent(probe))
        return item
    }

    private fun requestContent(probe: ProbeEntity): ObjectNode {
        val content =
            runCatching { objectMapper.valueToTree<ObjectNode>(ProbeContentMapper.toDto(probe)) }
                .getOrElse { JsonTrees.toSnakeCase(probe.content ?: JsonTrees.factory.objectNode()) as ObjectNode }

        DERIVED_FIELDS.forEach { content.remove(it) }
        RENAMED_FIELDS.forEach { (stored, requested) -> content.remove(stored)?.let { content.set<JsonNode>(requested, it) } }
        DEFAULTS[probe.protocol].orEmpty().forEach { (field, value) ->
            if (content.isAbsent(field)) content.set<JsonNode>(field, objectMapper.valueToTree(value))
        }
        return content
    }

    private companion object {
        const val NOTIFICATION_REQUIRED = "At least one notification is required: link a channel, or mark one as default"

        val DERIVED_FIELDS = listOf("host")

        val RENAMED_FIELDS = mapOf("notification_certified" to "notification_certificate")

        val DEFAULTS: Map<ProbeProtocol, Map<String, Any>> =
            mapOf(
                ProbeProtocol.PING to mapOf("ping_heartbeat_interval" to 1, "ping_numeric_output" to false),
                ProbeProtocol.DNS to mapOf("record_type" to "A"),
            )
    }
}
