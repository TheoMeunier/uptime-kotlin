package fr.tmenier.api.probes.services

import fr.tmenier.databases.probes.dtos.ProbeStatusMetrics
import fr.tmenier.databases.probes.dtos.ProbeUptimeDTO
import fr.tmenier.databases.probes.repositories.ProbeLogRollupRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.statuspages.dtos.UptimeCounts
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class ProbeUptimeService(
    private val probeRepository: ProbeRepository,
    private val rollupRepository: ProbeLogRollupRepository,
) {
    fun metrics(
        probeIds: Collection<UUID>? = null,
        now: Instant = Instant.now(),
    ): Map<UUID, ProbeStatusMetrics> {
        if (probeIds?.isEmpty() == true) return emptyMap()

        val enabledIds = probeRepository.findEnabledIds(probeIds)
        if (enabledIds.isEmpty()) return emptyMap()

        val watermark = rollupRepository.watermark()
        return combine(
            enabledIds,
            h24 = rollupRepository.uptimeCounts(enabledIds, now.minus(24, ChronoUnit.HOURS), now, watermark),
            d7 = rollupRepository.uptimeCounts(enabledIds, now.minus(7, ChronoUnit.DAYS), now, watermark),
            d30 = rollupRepository.uptimeCounts(enabledIds, now.minus(30, ChronoUnit.DAYS), now, watermark),
        )
    }

    companion object {
        private const val NO_DATA_UPTIME = 100.0

        fun combine(
            probeIds: Collection<UUID>,
            h24: Map<UUID, UptimeCounts>,
            d7: Map<UUID, UptimeCounts>,
            d30: Map<UUID, UptimeCounts>,
        ): Map<UUID, ProbeStatusMetrics> =
            probeIds.associateWith { probeId ->
                ProbeStatusMetrics(
                    probeId = probeId,
                    uptimes =
                        ProbeUptimeDTO(
                            h24 = h24[probeId]?.percent ?: NO_DATA_UPTIME,
                            d7 = d7[probeId]?.percent ?: NO_DATA_UPTIME,
                            d30 = d30[probeId]?.percent ?: NO_DATA_UPTIME,
                        ),
                    lastSuccessAt = d30[probeId]?.lastSuccessAt,
                )
            }
    }
}
