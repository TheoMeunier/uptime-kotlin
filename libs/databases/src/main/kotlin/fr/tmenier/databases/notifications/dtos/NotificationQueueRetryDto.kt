package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.model.ProbeResult
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class NotificationQueueRetryDto(
    val probeId: UUID,
    val taskId: UUID? = null,
    val notificationId: UUID? = null,
    val errorMessage: String,
    val channel: NotificationChannel,
    val event: NotificationEvent,
    val payload: ProbeResult,
)
