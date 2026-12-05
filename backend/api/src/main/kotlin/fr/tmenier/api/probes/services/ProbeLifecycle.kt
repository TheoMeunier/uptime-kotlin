package fr.tmenier.api.probes.services

import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.databases.dtos.StoreProbeDto
import tmenier.fr.databases.entities.ProbesEntity
import tmenier.fr.databases.mappers.ProbeContentMapper
import java.time.Instant

object ProbeLifecycle {
    data class EditEffects(
        val closeOpenIncident: Boolean,
    )

    data class SwitchEffects(
        val cancelPendingChecks: Boolean,
        val closeOpenIncident: Boolean,
    )

    fun applyEdit(
        probe: ProbesEntity,
        dto: StoreProbeDto,
        now: Instant,
    ): EditEffects {
        val disabled = probe.enabled && !dto.enabled

        probe.name = dto.name
        probe.interval = dto.interval
        probe.timeout = dto.timeout
        probe.intervalRetry = dto.intervalRetry
        probe.retry = dto.retry
        probe.protocol = dto.protocol
        probe.enabled = dto.enabled
        probe.description = dto.description
        probe.content = ProbeContentMapper.toEntity(dto.content).first
        probe.logRetentionDays = dto.logRetentionDays
        applyAlertRepeat(probe, dto.alertRepeatSeconds, now)

        return EditEffects(closeOpenIncident = disabled)
    }

    fun applySwitch(
        probe: ProbesEntity,
        enabled: Boolean,
        now: Instant,
    ): SwitchEffects {
        val status = if (enabled) ProbeMonitorLogStatus.SUCCESS else ProbeMonitorLogStatus.PAUSE

        probe.enabled = enabled
        probe.status = status
        probe.alertedStatus = status
        probe.nextAlertAt = null
        probe.alertRepeatCount = 0
        probe.failingSince = null
        probe.nextCheckAt = if (enabled) now else null

        return SwitchEffects(cancelPendingChecks = !enabled, closeOpenIncident = true)
    }

    private fun applyAlertRepeat(
        probe: ProbesEntity,
        alertRepeatSeconds: Int,
        now: Instant,
    ) {
        probe.alertRepeatSeconds = alertRepeatSeconds

        if (alertRepeatSeconds <= 0) {
            probe.nextAlertAt = null
            probe.alertRepeatCount = 0
            return
        }

        if (probe.alertedStatus == ProbeMonitorLogStatus.FAILURE && probe.nextAlertAt == null) {
            probe.nextAlertAt = now.plusSeconds(alertRepeatSeconds.toLong())
        }
    }
}
