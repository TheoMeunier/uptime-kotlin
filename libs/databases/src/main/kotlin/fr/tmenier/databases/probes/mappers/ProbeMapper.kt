package fr.tmenier.databases.probes.mappers

import fr.tmenier.databases.incidents.dtos.IncidentPeriodDto
import fr.tmenier.databases.maintenances.dtos.ProbeMaintenanceState
import fr.tmenier.databases.maintenances.entities.MaintenanceOccurrenceEntity
import fr.tmenier.databases.maintenances.mappers.MaintenanceMapper
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.dtos.ProbeListDTO
import fr.tmenier.databases.probes.dtos.ProbeMonitorDTO
import fr.tmenier.databases.probes.dtos.ProbePushDTO
import fr.tmenier.databases.probes.dtos.ProbeShowDTO
import fr.tmenier.databases.probes.dtos.ProbeStatusDTO
import fr.tmenier.databases.probes.dtos.ProbeStatusMetrics
import fr.tmenier.databases.probes.dtos.ProbeUptimeDTO
import fr.tmenier.databases.probes.dtos.ProbeWithNotificationsDTO
import fr.tmenier.databases.probes.dtos.ProbeWithNotificationsIdsDTO
import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.entities.ProbeMonitorLogEntity
import fr.tmenier.databases.probes.entities.ProbePushStateEntity
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.platform.time.toHumanReadable
import java.time.Duration
import java.time.Instant

object ProbeMapper {
    fun toEntity(dto: StoreProbeDto): ProbeEntity =
        ProbeEntity().apply {
            id = dto.id
            name = dto.name
            interval = dto.interval
            timeout = dto.timeout
            retry = dto.retry
            intervalRetry = dto.intervalRetry
            enabled = dto.enabled
            protocol = dto.protocol
            description = dto.description
            content = ProbeContentMapper.toEntity(dto.content).first
            alertedStatus = ProbeMonitorLogStatus.SUCCESS
            alertRepeatSeconds = dto.alertRepeatSeconds
            logRetentionDays = dto.logRetentionDays
        }

    fun toDto(entity: ProbeEntity): ProbeDTO =
        ProbeDTO(
            id = entity.id,
            name = entity.name,
            interval = entity.interval,
            timeout = entity.timeout,
            retry = entity.retry,
            intervalRetry = entity.intervalRetry,
            enabled = entity.enabled,
            protocol = entity.protocol,
            description = entity.description,
            lastRun = entity.lastRun,
            status = entity.status,
            alertRepeatSeconds = entity.alertRepeatSeconds,
            logRetentionDays = entity.logRetentionDays,
            tlsExpiresAt = entity.tlsExpiresAt,
            tlsCheckedAt = entity.tlsCheckedAt,
            content = ProbeContentMapper.toDto(entity),
            url = ProbeContentMapper.toUrl(ProbeContentMapper.toDto(entity)),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    fun toProbeListDto(entity: ProbeEntity): ProbeListDTO {
        val content = ProbeContentMapper.toDto(entity)

        return ProbeListDTO(
            id = entity.id,
            name = entity.name,
            url = ProbeContentMapper.toUrl(content),
            description = entity.description,
            status = entity.status,
            logRetentionDays = entity.logRetentionDays,
        )
    }

    fun toProbeWithNotificationsDto(entity: ProbeEntity): ProbeWithNotificationsDTO =
        ProbeWithNotificationsDTO(
            probe =
                ProbeDTO(
                    id = entity.id,
                    name = entity.name,
                    interval = entity.interval,
                    timeout = entity.timeout,
                    retry = entity.retry,
                    intervalRetry = entity.intervalRetry,
                    enabled = entity.enabled,
                    protocol = entity.protocol,
                    description = entity.description,
                    lastRun = entity.lastRun,
                    status = entity.status,
                    alertRepeatSeconds = entity.alertRepeatSeconds,
                    logRetentionDays = entity.logRetentionDays,
                    tlsExpiresAt = entity.tlsExpiresAt,
                    tlsCheckedAt = entity.tlsCheckedAt,
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt,
                    content = ProbeContentMapper.redactSecrets(ProbeContentMapper.toDto(entity)),
                ),
            notifications = entity.notifications.map { NotificationMapper.toDto(it) },
        )

    fun toProbeWithNotificationsIdsDto(
        entity: ProbeEntity,
        contentMapper: (ProbeContent) -> ProbeContent = ProbeContentMapper::redactSecrets,
    ): ProbeWithNotificationsIdsDTO =
        ProbeWithNotificationsIdsDTO(
            probe =
                ProbeDTO(
                    id = entity.id,
                    name = entity.name,
                    interval = entity.interval,
                    timeout = entity.timeout,
                    retry = entity.retry,
                    intervalRetry = entity.intervalRetry,
                    enabled = entity.enabled,
                    protocol = entity.protocol,
                    description = entity.description,
                    lastRun = entity.lastRun,
                    status = entity.status,
                    alertRepeatSeconds = entity.alertRepeatSeconds,
                    logRetentionDays = entity.logRetentionDays,
                    tlsExpiresAt = entity.tlsExpiresAt,
                    tlsCheckedAt = entity.tlsCheckedAt,
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt,
                    content = contentMapper(ProbeContentMapper.toDto(entity)),
                ),
            notifications = entity.notifications.map { it.id },
        )

    fun toShowDto(
        entity: ProbeEntity,
        monitors: List<ProbeMonitorLogEntity>,
        uptimes: ProbeUptimeDTO? = null,
        maintenance: ProbeMaintenanceState? = null,
        maintenancePeriods: List<MaintenanceOccurrenceEntity> = emptyList(),
        incidentPeriods: List<IncidentPeriodDto> = emptyList(),
        push: ProbePushStateEntity? = null,
        revealPushToken: Boolean = false,
    ): ProbeShowDTO {
        val content = ProbeContentMapper.toDto(entity)

        return ProbeShowDTO(
            probe =
                ProbeDTO(
                    id = entity.id,
                    name = entity.name,
                    interval = entity.interval,
                    timeout = entity.timeout,
                    retry = entity.retry,
                    intervalRetry = entity.intervalRetry,
                    enabled = entity.enabled,
                    protocol = entity.protocol,
                    description = entity.description,
                    lastRun = entity.lastRun,
                    status = entity.status,
                    alertRepeatSeconds = entity.alertRepeatSeconds,
                    logRetentionDays = entity.logRetentionDays,
                    tlsExpiresAt = entity.tlsExpiresAt,
                    tlsCheckedAt = entity.tlsCheckedAt,
                    content = ProbeContentMapper.redactSecrets(content),
                    url = ProbeContentMapper.toUrl(content),
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt,
                ),
            monitors =
                monitors.map {
                    ProbeMonitorDTO(
                        id = it.id,
                        status = it.status,
                        responseTime = it.responseTime,
                        message = it.message,
                        runAt = it.runAt,
                        underMaintenance = it.underMaintenance,
                    )
                },
            uptimes = uptimes,
            maintenance = maintenance?.current,
            nextMaintenance = maintenance?.next,
            maintenancePeriods = maintenancePeriods.map(MaintenanceMapper::toOccurrenceDto),
            incidentPeriods = incidentPeriods,
            push =
                push?.let {
                    ProbePushDTO(
                        token = it.token.takeIf { revealPushToken },
                        armedAt = it.armedAt,
                        lastPushAt = it.lastPushAt,
                        lastPushSignal = it.lastPushSignal,
                        lastPushMessage = it.lastPushMessage,
                        pushCount = it.pushCount,
                    )
                },
        )
    }

    fun toStatusDto(
        entity: ProbeEntity,
        metrics: ProbeStatusMetrics? = null,
    ): ProbeStatusDTO {
        val content = ProbeContentMapper.toDto(entity)

        val downSince =
            if (entity.status == ProbeMonitorLogStatus.FAILURE) {
                entity.failingSince
                    ?: metrics?.lastSuccessAt
                    ?: entity.createdAt
            } else {
                null
            }

        return ProbeStatusDTO(
            uptimes = metrics?.uptimes,
            downSince = downSince,
            downDuration = downSince?.let { Duration.between(it, Instant.now()).toHumanReadable() },
            maintenance = metrics?.maintenance?.current,
            nextMaintenance = metrics?.maintenance?.next,
            maintenanceDuration =
                metrics
                    ?.maintenanceSeconds
                    ?.takeIf { it > 0 }
                    ?.let { Duration.ofSeconds(it).toHumanReadable() },
            probe =
                ProbeListDTO(
                    id = entity.id,
                    name = entity.name,
                    url = ProbeContentMapper.toUrl(content),
                    description = entity.description,
                    status = entity.status,
                ),
            monitors =
                entity.probesMonitorLogs.map {
                    ProbeMonitorDTO(
                        id = it.id,
                        status = it.status,
                        responseTime = it.responseTime,
                        message = it.message,
                        runAt = it.runAt,
                        underMaintenance = it.underMaintenance,
                    )
                },
        )
    }
}
