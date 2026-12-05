package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeProtocol
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class StoreProbeDto(
    val id: UUID,
    val name: String,
    val interval: Int,
    val timeout: Int,
    val intervalRetry: Int,
    val retry: Int,
    val protocol: ProbeProtocol,
    val enabled: Boolean,
    val description: String?,
    val content: ProbeContent,
    val alertRepeatSeconds: Int = 0,
    val logRetentionDays: Int? = null,
)
