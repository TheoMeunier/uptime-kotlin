package fr.tmenier.core.notifications.service

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class NotificationJob(
    val probeId: UUID,
    val result: ProbeResult,
    val previousStatus: ProbeMonitorLogStatus,
)
