package fr.tmenier.databases.probes.dtos

import com.fasterxml.jackson.annotation.JsonInclude
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class ProbeListDTO(
    val id: UUID,
    val name: String,
    val description: String? = null,
    val url: String? = null,
    val status: ProbeMonitorLogStatus,
    @field:JsonInclude(JsonInclude.Include.NON_NULL)
    val logRetentionDays: Int? = null,
    @field:JsonInclude(JsonInclude.Include.NON_NULL)
    val tagIds: List<UUID>? = null,
)
