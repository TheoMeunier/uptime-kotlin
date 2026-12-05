package fr.tmenier.databases.dashboard.repositories

import fr.tmenier.databases.dashboard.dtos.DashboardActivity
import fr.tmenier.databases.dashboard.dtos.HourlyActivity
import fr.tmenier.databases.dashboard.dtos.IncidentEventDto
import fr.tmenier.databases.dashboard.dtos.MonitorSummary
import fr.tmenier.databases.incidents.entities.IncidentEntity
import fr.tmenier.databases.incidents.model.IncidentEventType
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.repositories.ProbeLogRollupRepository
import fr.tmenier.databases.probes.repositories.RollupSplit
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import java.sql.Timestamp
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZonedDateTime

@ApplicationScoped
class DashboardRepository(
    private val em: EntityManager,
    private val rollupRepository: ProbeLogRollupRepository,
    private val clock: Clock,
) {
    fun getMonitorsSummary(): MonitorSummary {
        val jpql =
            """
            SELECT
              COUNT(p),
              SUM(CASE WHEN p.status = 0 OR p.status = 4 THEN 1 ELSE 0 END),
              SUM(CASE WHEN p.status = 3 THEN 1 ELSE 0 END),
              COALESCE(ROUND(AVG(CASE WHEN p.status = 0 OR p.status = 4 THEN 1.0 ELSE 0.0 END) * 100, 2), 0)
            FROM ProbeEntity p
            WHERE p.enabled = true
            """.trimIndent()

        val single = em.createQuery(jpql).singleResult as Array<*>

        return MonitorSummary(
            totalMonitors = (single[0] as Number).toLong(),
            totalMonitorsSuccess = ((single[1] as Number?) ?: 0L).toLong(),
            totalMonitorsFailures = ((single[2] as Number?) ?: 0L).toLong(),
            avgUptimePercent = ((single[3] as Number?) ?: 0.0).toDouble(),
        )
    }

    fun getLast24hActivity(): DashboardActivity {
        val now = clock.instant()
        val split = RollupSplit.of(now.minus(Duration.ofHours(24)), now, rollupRepository.watermark())

        @Suppress("UNCHECKED_CAST")
        val rows =
            em
                .createNativeQuery(
                    """
                    SELECT s.hour, SUM(s.checks), SUM(s.up), SUM(s.down), SUM(s.rt_sum), SUM(s.rt_count)
                    FROM (
                        SELECT h.bucket_start                         AS hour,
                               h.checks_total + h.checks_maintenance  AS checks,
                               h.checks_success + h.checks_degraded   AS up,
                               h.checks_failure                       AS down,
                               h.response_time_sum                    AS rt_sum,
                               h.response_time_count                  AS rt_count
                        FROM probes p
                        CROSS JOIN LATERAL (
                            SELECT x.*
                            FROM probe_logs_hourly x
                            WHERE x.probe_id = p.id
                              AND x.bucket_start >= CAST(:rollupStart AS timestamptz)
                              AND x.bucket_start < CAST(:rollupEnd AS timestamptz)
                        ) h
                        WHERE p.enabled = true
                        UNION ALL
                        SELECT date_trunc('hour', l.run_at, 'UTC'), 1,
                               CASE WHEN NOT l.under_maintenance AND l.status IN (:success, :degraded) THEN 1 ELSE 0 END,
                               CASE WHEN NOT l.under_maintenance AND l.status = :failure THEN 1 ELSE 0 END,
                               CASE WHEN l.status IN (:success, :warning, :degraded) THEN l.response_time ELSE 0 END,
                               CASE WHEN l.status IN (:success, :warning, :degraded) THEN 1 ELSE 0 END
                        FROM probes_monitors_logs l
                        JOIN probes p ON p.id = l.probe_id
                        WHERE p.enabled = true
                          AND l.run_at > CAST(:from AS timestamptz)
                          AND l.run_at < CAST(:rollupStart AS timestamptz)
                        UNION ALL
                        SELECT date_trunc('hour', l.run_at, 'UTC'), 1,
                               CASE WHEN NOT l.under_maintenance AND l.status IN (:success, :degraded) THEN 1 ELSE 0 END,
                               CASE WHEN NOT l.under_maintenance AND l.status = :failure THEN 1 ELSE 0 END,
                               CASE WHEN l.status IN (:success, :warning, :degraded) THEN l.response_time ELSE 0 END,
                               CASE WHEN l.status IN (:success, :warning, :degraded) THEN 1 ELSE 0 END
                        FROM probes_monitors_logs l
                        JOIN probes p ON p.id = l.probe_id
                        WHERE p.enabled = true
                          AND l.run_at >= CAST(:rollupEnd AS timestamptz)
                          AND l.run_at <= CAST(:to AS timestamptz)
                    ) s
                    GROUP BY s.hour
                    ORDER BY s.hour
                    """.trimIndent(),
                ).setParameter("from", split.from)
                .setParameter("to", split.to)
                .setParameter("rollupStart", split.rollupStart)
                .setParameter("rollupEnd", split.rollupEnd)
                .setParameter("success", ProbeMonitorLogStatus.SUCCESS.ordinal)
                .setParameter("warning", ProbeMonitorLogStatus.WARNING.ordinal)
                .setParameter("failure", ProbeMonitorLogStatus.FAILURE.ordinal)
                .setParameter("degraded", ProbeMonitorLogStatus.DEGRADED.ordinal)
                .resultList as List<Array<Any?>>

        return DashboardActivity(
            rows.map { row ->
                HourlyActivity(
                    hour = toInstant(row[0], "hour"),
                    checks = (row[1] as Number).toLong(),
                    up = (row[2] as Number).toLong(),
                    down = (row[3] as Number).toLong(),
                    responseTimeSum = (row[4] as Number).toLong(),
                    responseTimeCount = (row[5] as Number).toLong(),
                )
            },
        )
    }

    fun getRecentEvents(limit: Int = 15): List<IncidentEventDto> =
        em
            .createQuery(
                """
                SELECT i FROM IncidentEntity i JOIN FETCH i.probe
                ORDER BY COALESCE(i.endedAt, i.startedAt) DESC, i.id
                """.trimIndent(),
                IncidentEntity::class.java,
            ).setMaxResults(limit)
            .resultList
            .flatMap(::eventsOf)
            .sortedWith(compareByDescending<IncidentEventDto> { it.at }.thenByDescending { it.type })
            .take(limit)

    private fun eventsOf(incident: IncidentEntity): List<IncidentEventDto> {
        val opened =
            IncidentEventDto(
                incidentId = incident.id,
                probeId = incident.probe.id,
                probeName = incident.probe.name,
                type = IncidentEventType.OPENED,
                at = incident.startedAt,
                message = incident.openingMessage,
                ongoing = incident.endedAt == null,
                durationSeconds = null,
                closedReason = null,
            )
        val endedAt = incident.endedAt ?: return listOf(opened)

        val closed =
            opened.copy(
                type = IncidentEventType.CLOSED,
                at = endedAt,
                durationSeconds = incident.durationSeconds,
                closedReason = incident.closedReason,
            )
        return listOf(closed, opened)
    }

    private fun toInstant(
        value: Any?,
        column: String,
    ): Instant =
        when (value) {
            is Instant -> value
            is OffsetDateTime -> value.toInstant()
            is ZonedDateTime -> value.toInstant()
            is Timestamp -> value.toInstant()
            else -> error("Unsupported timestamp type for column '$column': ${value?.javaClass?.name}")
        }
}
