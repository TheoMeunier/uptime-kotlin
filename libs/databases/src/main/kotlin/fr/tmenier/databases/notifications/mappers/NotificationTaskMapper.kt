package fr.tmenier.databases.notifications.mappers

import com.fasterxml.jackson.databind.JsonNode
import fr.tmenier.databases.notifications.dtos.NotificationQueueDto
import fr.tmenier.databases.notifications.entities.NotificationTaskEntity
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.json.Json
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
