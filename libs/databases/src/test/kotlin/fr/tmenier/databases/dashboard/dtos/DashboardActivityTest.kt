package fr.tmenier.databases.dashboard.dtos

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class DashboardActivityTest {
    private val first = Instant.parse("2026-12-05T10:00:00Z")
    private val second = Instant.parse("2026-12-05T11:00:00Z")

    private val activity =
        DashboardActivity(
            listOf(
                HourlyActivity(first, checks = 10, up = 8, down = 2, responseTimeSum = 800, responseTimeCount = 8),
                HourlyActivity(second, checks = 3, up = 0, down = 3, responseTimeSum = 0, responseTimeCount = 0),
            ),
        )

    @Test
    fun `the 24h average is weighted by the number of response times, not an average of hourly averages`() {
        val metrics = activity.responseMetrics()

        assertEquals(100.0, metrics.avgResponseTimeMs)
        assertEquals(13L, metrics.countChecks24h)
    }

    @Test
    fun `an hour without response time shows zero latency`() {
        assertEquals(
            listOf(SparklinePoint(first, 100.0), SparklinePoint(second, 0.0)),
            activity.latencySparkline(),
        )
    }

    @Test
    fun `bars and check counts keep one entry per hour, oldest first`() {
        assertEquals(listOf(IncidentBar(first, 8, 2), IncidentBar(second, 0, 3)), activity.incidentBars())
        assertEquals(listOf(SparklinePoint(first, 10.0), SparklinePoint(second, 3.0)), activity.checksSparkline())
    }

    @Test
    fun `no activity gives zeros`() {
        val metrics = DashboardActivity(emptyList()).responseMetrics()

        assertEquals(0.0, metrics.avgResponseTimeMs)
        assertEquals(0L, metrics.countChecks24h)
    }
}
