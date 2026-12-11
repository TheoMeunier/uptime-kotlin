package fr.tmenier.api.deployments

import fr.tmenier.api.probes.actions.ShowProbeAction
import fr.tmenier.core.probes.jobs.ProbeLogRollupJob
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.repositories.ProbeLogRollupRepository
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * The response-time chart used to get the latest 500 raw checks: with one check a minute,
 * "last 24 hours" and "last 7 days" both started about eight hours ago.
 */
@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class ProbeResponseTimeSeriesTest {
    @Inject
    lateinit var fixtures: RollupFixtures

    @Inject
    lateinit var rollups: ProbeLogRollupRepository

    @Inject
    lateinit var rollupJob: ProbeLogRollupJob

    @Inject
    lateinit var showProbe: ShowProbeAction

    @Inject
    lateinit var em: EntityManager

    private val probes = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        probes.forEach(fixtures::deleteProbe)
        fixtures.setWatermark(null)
    }

    @Test
    fun `the last 24 hours start 24 hours ago, not 500 checks ago`() {
        fixtures.setWatermark(null)
        val probe = fixtures.probe().also(probes::add)
        val now = Instant.now()
        // One check a minute for 30 hours: 1 800 rows, far past the 500 raw rows the page also returns.
        everyMinute(probe, from = now.minus(30, ChronoUnit.HOURS), to = now, responseTime = 100)

        val shown = showProbe.execute(probe, hours = 24, revealPushToken = false)
        assertNotNull(shown.responseTimes, "the page gets a summarised series")
        val series = shown.responseTimes!!

        assertEquals(500, shown.monitors.size, "the raw checks stay capped, for the log tab")
        assertEquals(240L, series.bucketSeconds)
        val first = series.points.first().at
        assertTrue(
            Duration.between(now.minus(24, ChronoUnit.HOURS), first).abs() <= Duration.ofMinutes(5),
            "the series starts at the beginning of the range, got $first",
        )
        assertTrue(series.points.size in 355..362, "about 360 buckets, got ${series.points.size}")
        assertEquals(100L, series.average)
        assertEquals(100L, series.current)
    }

    @Test
    fun `seven days read the hourly rollups once raw logs are purged`() {
        val probe = fixtures.probe().also(probes::add)
        val now = Instant.parse("2026-10-20T14:30:00Z")
        val fiveDaysAgo = Instant.parse("2026-10-15T10:00:00Z")
        fixtures.setWatermark(fiveDaysAgo.minus(1, ChronoUnit.DAYS))
        fixtures.log(probe, fiveDaysAgo.plusSeconds(60), SUCCESS, responseTime = 100)
        fixtures.log(probe, fiveDaysAgo.plusSeconds(120), WARNING, responseTime = 300)
        fixtures.log(probe, fiveDaysAgo.plusSeconds(180), FAILURE, responseTime = 5_000)
        fixtures.log(probe, now.minusSeconds(600), SUCCESS, responseTime = 40)
        rollupJob.rollUp(now)
        fixtures.deleteRawBefore(probe, now.minus(1, ChronoUnit.DAYS))

        val points =
            rollups.responseTimeSeries(probe, now.minus(7, ChronoUnit.DAYS), now, ShowProbeAction.responseTimeBucket(168))

        assertEquals(2, points.size, "the purged hour comes from the rollup, the last check from the raw table")
        val purgedHour = points.first()
        assertEquals(fiveDaysAgo, purgedHour.start)
        assertEquals(2L, purgedHour.count, "the timeout is not a response time")
        assertEquals(400L, purgedHour.sum)
        assertEquals(100L, purgedHour.min)
        assertEquals(300L, purgedHour.max)
        assertEquals(40L, points.last().sum)
    }

    @Test
    fun `short ranges keep a fine grain from the raw table`() {
        val probe = fixtures.probe().also(probes::add)
        val now = Instant.parse("2026-10-20T14:30:00Z")
        fixtures.setWatermark(Instant.parse("2026-10-20T14:00:00Z"))
        everyMinute(probe, from = now.minus(1, ChronoUnit.HOURS), to = now, responseTime = 20)

        val points = rollups.responseTimeSeries(probe, now.minus(1, ChronoUnit.HOURS), now, ShowProbeAction.responseTimeBucket(1))

        assertEquals(Duration.ofSeconds(10), ShowProbeAction.responseTimeBucket(1))
        assertEquals(60, points.size, "one check a minute, one point each: hourly rollups are not used")
    }

    private fun everyMinute(
        probe: UUID,
        from: Instant,
        to: Instant,
        responseTime: Int,
    ) = QuarkusTransaction.requiringNew().run {
        em
            .createNativeQuery(
                """
                INSERT INTO probes_monitors_logs (id, probe_id, status, response_time, message, run_at, under_maintenance)
                SELECT gen_random_uuid(), :probe, :status, :responseTime, 'test', t, false
                FROM generate_series(CAST(:from AS timestamptz), CAST(:to AS timestamptz) - interval '1 second',
                                     interval '1 minute') t
                """.trimIndent(),
            ).setParameter("probe", probe)
            .setParameter("status", SUCCESS)
            .setParameter("responseTime", responseTime)
            .setParameter("from", from)
            .setParameter("to", to)
            .executeUpdate()
    }

    companion object {
        private val SUCCESS = ProbeMonitorLogStatus.SUCCESS.ordinal
        private val WARNING = ProbeMonitorLogStatus.WARNING.ordinal
        private val FAILURE = ProbeMonitorLogStatus.FAILURE.ordinal
    }
}
