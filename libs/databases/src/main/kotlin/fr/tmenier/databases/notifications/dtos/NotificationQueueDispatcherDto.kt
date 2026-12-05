package fr.tmenier.databases.notifications.dtos

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class NotificationQueueDispatcherDto(
    val probeId: UUID,
    val taskId: UUID,
    val result: ProbeResult,
    val status: ProbeMonitorLogStatus,
)
