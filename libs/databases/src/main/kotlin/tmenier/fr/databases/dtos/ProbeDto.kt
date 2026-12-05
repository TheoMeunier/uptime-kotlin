package tmenier.fr.databases.dtos

import com.fasterxml.jackson.annotation.JsonInclude
import fr.tmenier.databases.incidents.dtos.IncidentPeriodDto
import fr.tmenier.databases.maintenances.dtos.MaintenanceOccurrenceDto
import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceDto
import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceState
import fr.tmenier.databases.notifications.dtos.NotificationDto
import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.common.enums.probes.PushSignal
import java.time.Instant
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
)

@RegisterForReflection
data class ProbeShowDTO(
    val probe: ProbeDTO,
    val monitors: List<ProbeMonitorDTO>,
    val uptimes: ProbeUptimeDTO? = null,
    val maintenance: ProbeMaintenanceDto? = null,
    val nextMaintenance: ProbeMaintenanceDto? = null,
    val maintenancePeriods: List<MaintenanceOccurrenceDto> = emptyList(),
    val incidentPeriods: List<IncidentPeriodDto> = emptyList(),
    val push: ProbePushDTO? = null,
)

@RegisterForReflection
data class ProbePushDTO(
    val token: String?,
    val armedAt: Instant,
    val lastPushAt: Instant?,
    val lastPushSignal: PushSignal?,
    val lastPushMessage: String?,
    val pushCount: Long,
)

@RegisterForReflection
data class ProbeStatusDTO(
    val probe: ProbeListDTO,
    val monitors: List<ProbeMonitorDTO>,
    val uptimes: ProbeUptimeDTO? = null,
    val downSince: Instant? = null,
    val downDuration: String? = null,
    val maintenance: ProbeMaintenanceDto? = null,
    val nextMaintenance: ProbeMaintenanceDto? = null,
    val maintenanceDuration: String? = null,
)

@RegisterForReflection
data class ProbeStatusMetrics(
    val probeId: UUID,
    val uptimes: ProbeUptimeDTO,
    val lastSuccessAt: Instant?,
    val maintenance: ProbeMaintenanceState? = null,
    val maintenanceSeconds: Long = 0L,
)

@RegisterForReflection
data class ProbeWithNotificationsDTO(
    val probe: ProbeDTO,
    val notifications: List<NotificationDto>,
)

@RegisterForReflection
data class ProbeWithNotificationsIdsDTO(
    val probe: ProbeDTO,
    val notifications: List<UUID>,
)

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

@RegisterForReflection
data class UpdateLastRunDto(
    val id: UUID,
    val status: ProbeMonitorLogStatus?,
    val lastRun: Instant,
)

@RegisterForReflection
data class ProbeUptimeDTO(
    val h24: Double,
    val d7: Double,
    val d30: Double,
)

@RegisterForReflection
data class ProbesStatusFingerprint(
    val enabledProbes: Long,
    val failingProbes: Long,
    val lastProbeUpdateAt: Instant?,
    val logsInWindow: Long,
    val lastLogAt: Instant?,
)
