package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationEvent
import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.probes.QueueJobStatus
import tmenier.fr.databases.dtos.ProbeDTO
import java.time.Duration
import java.util.UUID

@RegisterForReflection
data class NotificationQueueDto(
    val id: UUID,
    val probe: ProbeDTO,
    val notification: NotificationDto,
    val taskId: UUID? = null,
    val status: QueueJobStatus,
    val event: NotificationEvent,
    val payload: ProbeResult,
    val reminderIndex: Int,
    val downtime: Duration? = null,
    val attemptCount: Int,
    val maxAttempts: Int,
)
