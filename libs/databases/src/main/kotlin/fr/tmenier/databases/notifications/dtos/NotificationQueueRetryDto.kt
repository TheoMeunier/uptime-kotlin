package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.notifications.model.NotificationChannelsEnum
import fr.tmenier.databases.notifications.model.NotificationEvent
import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.common.dtos.ProbeResult
import java.util.UUID

@RegisterForReflection
data class NotificationQueueRetryDto(
    val probeId: UUID,
    val taskId: UUID? = null,
    val notificationId: UUID? = null,
    val errorMessage: String,
    val channel: NotificationChannelsEnum,
    val event: NotificationEvent,
    val payload: ProbeResult,
)
