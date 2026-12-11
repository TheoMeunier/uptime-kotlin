package fr.tmenier.api.probes.actions

import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.databases.probes.dtos.ProbeResponseTimePointDTO
import fr.tmenier.databases.probes.dtos.ProbeResponseTimesDTO
import fr.tmenier.databases.probes.dtos.ProbeShowDTO
import fr.tmenier.databases.probes.dtos.ProbeUptimeDTO
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.repositories.ProbeLogRollupRepository
import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.NotFoundException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class ShowProbeAction(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
    private val incidentRepository: IncidentRepository,
    private val rollupRepository: ProbeLogRollupRepository,
    private val probePushStateRepository: ProbePushStateRepository,
    private val clock: Clock,
) {
    fun execute(
        probeId: UUID,
        hours: Long,
        revealPushToken: Boolean,
    ): ProbeShowDTO {
        val probeEntity =
            probeRepository.findByIdOrNull(probeId)
                ?: run {
                    logger.warn { "Probe details requested for unknown probe $probeId" }
                    throw NotFoundException("Probe not found")
                }

        val validHours = setOf(1L, 3L, 6L, 24L, 168L)
        if (hours !in validHours) {
            throw BadRequestException("hours must be one of: 1, 3, 6, 24, 168")
        }

        val now = clock.instant()
        val from = now.minus(hours, ChronoUnit.HOURS)
        val monitors =
            probeMonitorRepository.findByProbeAfter(
                probeId = probeId,
                after = from,
            )
        val watermark = rollupRepository.watermark()
        val uptimes = computeUptimes(probeId, now, watermark)
        val responseTimes =
            computeResponseTimes(
                probeId = probeId,
                from = from,
                to = now,
                hours = hours,
                watermark = watermark,
                current = monitors.lastOrNull()?.responseTime,
            )

        val maintenance =
            maintenanceOccurrenceRepository
                .findMaintenanceStateByProbe(
                    at = now,
                    horizon = now.plus(Duration.ofDays(MAINTENANCE_LOOKAHEAD_DAYS)),
                )[probeId]
        val maintenancePeriods =
            maintenanceOccurrenceRepository.findByProbeBetween(
                probeId = probeId,
                from = from,
                to = now,
            )
        val incidentPeriods = incidentRepository.findPeriods(probeId = probeId, from = from, to = now)

        return ProbeMapper.toShowDto(
            entity = probeEntity,
            monitors = monitors,
            uptimes = uptimes,
            maintenance = maintenance,
            maintenancePeriods = maintenancePeriods,
            incidentPeriods = incidentPeriods,
            push =
                probePushStateRepository
                    .takeIf { probeEntity.protocol == ProbeProtocol.PUSH }
                    ?.findByProbeId(probeId),
            revealPushToken = revealPushToken,
            responseTimes = responseTimes,
        )
    }

    private fun computeUptimes(
        probeId: UUID,
        now: Instant,
        watermark: Instant?,
    ): ProbeUptimeDTO =
        ProbeUptimeDTO(
            h24 = computeUptime(probeId, now.minus(24, ChronoUnit.HOURS), now, watermark),
            d7 = computeUptime(probeId, now.minus(7, ChronoUnit.DAYS), now, watermark),
            d30 = computeUptime(probeId, now.minus(30, ChronoUnit.DAYS), now, watermark),
        )

    private fun computeUptime(
        probeId: UUID,
        from: Instant,
        to: Instant,
        watermark: Instant?,
    ): Double =
        rollupRepository
            .uptimeCounts(listOf(probeId), from, to, watermark)[probeId]
            ?.percent ?: 100.0

    private fun computeResponseTimes(
        probeId: UUID,
        from: Instant,
        to: Instant,
        hours: Long,
        watermark: Instant?,
        current: Long?,
    ): ProbeResponseTimesDTO {
        val bucket = responseTimeBucket(hours)
        val buckets = rollupRepository.responseTimeSeries(probeId, from, to, bucket, watermark)
        val count = buckets.sumOf { it.count }
        return ProbeResponseTimesDTO(
            bucketSeconds = bucket.seconds,
            points =
                buckets.map {
                    ProbeResponseTimePointDTO(
                        at = it.start,
                        average = Math.round(it.sum.toDouble() / it.count),
                        min = it.min,
                        max = it.max,
                    )
                },
            current = current,
            average = if (count > 0) Math.round(buckets.sumOf { it.sum }.toDouble() / count) else null,
            min = buckets.minOfOrNull { it.min },
            max = buckets.maxOfOrNull { it.max },
        )
    }

    companion object {
        private const val MAINTENANCE_LOOKAHEAD_DAYS = 30L

        /**
         * About 360 points whatever the range; seven days lands on the hourly rollups so the
         * series still holds once raw logs are purged.
         */
        fun responseTimeBucket(hours: Long): Duration = if (hours >= 168L) Duration.ofHours(1) else Duration.ofSeconds(hours * 10)
    }
}
