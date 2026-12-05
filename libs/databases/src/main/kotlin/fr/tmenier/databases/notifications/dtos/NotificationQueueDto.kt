package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.model.QueueJobStatus
import io.quarkus.runtime.annotations.RegisterForReflection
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
