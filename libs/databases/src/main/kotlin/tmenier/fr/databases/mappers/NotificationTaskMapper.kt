package tmenier.fr.databases.mappers

import com.fasterxml.jackson.databind.JsonNode
import fr.tmenier.platform.json.Json
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.databases.dtos.NotificationQueueDto
import tmenier.fr.databases.entities.NotificationTaskEntity
import java.time.Duration

object NotificationTaskMapper {
    private val objectMapper = Json.mapper

    fun payloadToEntity(payload: ProbeResult): JsonNode = objectMapper.valueToTree(payload)

    fun payloadToDto(entity: NotificationTaskEntity): ProbeResult = objectMapper.treeToValue(entity.payload, ProbeResult::class.java)

    fun toDtoWithRelation(entity: NotificationTaskEntity): NotificationQueueDto =
        NotificationQueueDto(
            id = entity.id,
            probe = entity.probe.let { ProbeMapper.toDto(it) },
            notification = entity.notification.let { NotificationMapper.toDto(it, withSecrets = true) },
            taskId = entity.checkTaskId,
            status = entity.status,
            event = entity.event,
            payload = payloadToDto(entity),
            reminderIndex = entity.reminderIndex,
            downtime = entity.downtimeSeconds?.let(Duration::ofSeconds),
            attemptCount = entity.attemptCount,
            maxAttempts = entity.maxAttempts,
        )
}
