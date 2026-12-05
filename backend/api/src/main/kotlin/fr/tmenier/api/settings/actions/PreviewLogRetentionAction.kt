package fr.tmenier.api.settings.actions

import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.settings.dtos.LogRetentionPreviewDto
import fr.tmenier.databases.settings.model.LogRetention
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class PreviewLogRetentionAction(
    private val probeMonitorRepository: ProbeMonitorRepository,
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    fun forInstanceDefault(days: Int?): LogRetentionPreviewDto {
        val effective = LogRetention.effective(null, days)

        return LogRetentionPreviewDto(
            retentionDays = effective,
            logsToDelete =
                effective
                    ?.let { probeMonitorRepository.countOlderThanForInheritingProbes(cutoff(it)) }
                    ?: 0L,
            totalLogs = probeMonitorRepository.countForInheritingProbes(),
            oldestLogAt = probeMonitorRepository.oldestRunAtForInheritingProbes(),
        )
    }

    fun forProbe(
        probeId: UUID,
        overrideDays: Int?,
    ): LogRetentionPreviewDto {
        val effective = LogRetention.effective(overrideDays, instanceSettingsRepository.defaultLogRetentionDays())

        return LogRetentionPreviewDto(
            retentionDays = effective,
            logsToDelete =
                effective
                    ?.let { probeMonitorRepository.countOlderThanForProbe(probeId, cutoff(it)) }
                    ?: 0L,
            totalLogs = probeMonitorRepository.countForProbe(probeId),
            oldestLogAt = probeMonitorRepository.oldestRunAtForProbe(probeId),
        )
    }

    private fun cutoff(days: Int): Instant = Instant.now().minus(days.toLong(), ChronoUnit.DAYS)
}
