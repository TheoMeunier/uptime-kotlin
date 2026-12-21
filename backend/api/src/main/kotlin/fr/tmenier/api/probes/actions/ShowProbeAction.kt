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
import fr.tmenier.platform.web.BadRequestException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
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

        val bucket =
            RESPONSE_TIME_BUCKETS[hours]
                ?: throw BadRequestException("hours must be one of: 1, 3, 6, 24, 168")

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
                bucket = bucket,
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
        bucket: Duration,
        watermark: Instant?,
        current: Long?,
    ): ProbeResponseTimesDTO {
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
         * The ranges the page offers, and the response-time bucket of each: about 360 points
         * whatever the range; seven days lands on the hourly rollups so the series still holds
         * once raw logs are purged. A lookup, not arithmetic on the requested value.
         */
        private val RESPONSE_TIME_BUCKETS: Map<Long, Duration> =
            mapOf(
                1L to Duration.ofSeconds(10),
                3L to Duration.ofSeconds(30),
                6L to Duration.ofMinutes(1),
                24L to Duration.ofMinutes(4),
                168L to Duration.ofHours(1),
            )

        fun responseTimeBucket(hours: Long): Duration = RESPONSE_TIME_BUCKETS[hours] ?: throw IllegalArgumentException("Unsupported range: $hours hours")
    }
}
