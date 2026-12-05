package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ProbeDTO(
    val id: UUID,
    val name: String,
    val interval: Int,
    val timeout: Int,
    val retry: Int,
    val intervalRetry: Int,
    val enabled: Boolean,
    val protocol: ProbeProtocol,
    val description: String?,
    val lastRun: Instant?,
    val status: ProbeMonitorLogStatus,
    val alertRepeatSeconds: Int = 0,
    val logRetentionDays: Int? = null,
    val content: ProbeContent,
    val regionsOrder: List<String>? = null,
    val url: String? = null,
    val tlsExpiresAt: Instant? = null,
    val tlsCheckedAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
)
