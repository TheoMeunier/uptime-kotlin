package fr.tmenier.api.backup.sections

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.model.BackupItemKind
import fr.tmenier.api.backup.restore.RestoreContext
import fr.tmenier.api.backup.services.RequestReader
import fr.tmenier.api.backup.support.JsonTrees
import fr.tmenier.api.notifications.actions.SaveNotificationAction
import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.requests.OnCreate
import fr.tmenier.api.notifications.services.ResolveNotificationContentService
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class NotificationBackupSection(
    override val requestReader: RequestReader,
    private val notificationRepository: NotificationRepository,
    private val saveNotificationAction: SaveNotificationAction,
    private val contentService: ResolveNotificationContentService,
    private val objectMapper: ObjectMapper,
) : RequestBackupSection<BaseSaveNotificationRequest>() {
    override val kind = BackupItemKind.NOTIFICATION
    override val requestType = BaseSaveNotificationRequest::class.java
    override val validationGroups: Array<Class<*>> = arrayOf(OnCreate::class.java)

    override fun backup(): List<ObjectNode> = notificationRepository.getAll().sortedBy { it.name }.map(::toItem)

    override fun existingKeys(): Map<String, UUID> = notificationRepository.getAll().associate { it.name to it.id }

    override fun rules(
        request: BaseSaveNotificationRequest,
        context: RestoreContext,
    ): List<String> = listOfNotNull(violationOf { contentService.resolve(request, isUpdate = false, existingNotification = null) })

    override fun store(request: BaseSaveNotificationRequest): UUID = saveNotificationAction.execute(request)

    private fun toItem(channel: NotificationsChannelEntity): ObjectNode {
        val item = JsonTrees.factory.objectNode()
        item.put(BackupSection.REF, channel.id.toString())
        item.put("name", channel.name)
        item.set<JsonNode>("notification_type", objectMapper.valueToTree(channel.type))
        item.put("is_default", channel.isDefault)

        (channel.content?.let(JsonTrees::toSnakeCase) as? ObjectNode)?.let { JsonTrees.mergeMissing(item, it) }
        return item
    }
}
