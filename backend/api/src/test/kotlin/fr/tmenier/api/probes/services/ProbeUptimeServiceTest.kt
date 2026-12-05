package fr.tmenier.api.probes.services

import fr.tmenier.databases.probes.dtos.ProbeUptimeDTO
import fr.tmenier.databases.statuspages.dtos.UptimeCounts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ProbeUptimeServiceTest {
    private val probe = UUID.randomUUID()
    private val lastSuccess = Instant.parse("2026-11-27T08:00:00Z")

    @Test
    fun `computes each window from its own counts`() {
        val metrics =
            ProbeUptimeService
                .combine(
                    listOf(probe),
                    h24 = mapOf(probe to UptimeCounts(total = 4, successes = 3, lastSuccessAt = null)),
                    d7 = mapOf(probe to UptimeCounts(total = 10, successes = 9, lastSuccessAt = null)),
                    d30 = mapOf(probe to UptimeCounts(total = 100, successes = 99, lastSuccessAt = lastSuccess)),
                ).getValue(probe)

        assertEquals(ProbeUptimeDTO(h24 = 75.0, d7 = 90.0, d30 = 99.0), metrics.uptimes)
        assertEquals(lastSuccess, metrics.lastSuccessAt, "the last success comes from the widest window")
    }

    @Test
    fun `a Probe without checks in a window is at 100 percent on it`() {
        val metrics =
            ProbeUptimeService
                .combine(
                    listOf(probe),
                    h24 = emptyMap(),
                    d7 = emptyMap(),
                    d30 = mapOf(probe to UptimeCounts(total = 2, successes = 1, lastSuccessAt = lastSuccess)),
                ).getValue(probe)

        assertEquals(ProbeUptimeDTO(h24 = 100.0, d7 = 100.0, d30 = 50.0), metrics.uptimes)
    }

    @Test
    fun `a Probe never checked has every window at 100 percent and no last success`() {
        val metrics = ProbeUptimeService.combine(listOf(probe), emptyMap(), emptyMap(), emptyMap()).getValue(probe)

        assertEquals(ProbeUptimeDTO(h24 = 100.0, d7 = 100.0, d30 = 100.0), metrics.uptimes)
        assertNull(metrics.lastSuccessAt)
    }

    @Test
    fun `only the requested Probes are returned`() {
        val other = UUID.randomUUID()
        val counts = mapOf(other to UptimeCounts(total = 1, successes = 0, lastSuccessAt = null))

        assertEquals(setOf(probe), ProbeUptimeService.combine(listOf(probe), counts, counts, counts).keys)
    }
}
