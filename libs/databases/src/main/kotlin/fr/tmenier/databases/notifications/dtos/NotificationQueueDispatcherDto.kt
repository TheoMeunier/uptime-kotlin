package fr.tmenier.databases.notifications.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import java.util.UUID

@RegisterForReflection
data class NotificationQueueDispatcherDto(
    val probeId: UUID,
    val taskId: UUID,
    val result: ProbeResult,
    val status: ProbeMonitorLogStatus,
)
