package fr.tmenier.api.probes.services

import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ProbeLifecycleTest {
    private val now = Instant.parse("2026-11-28T10:00:00Z")

    private fun probe(
        enabled: Boolean = true,
        alertedStatus: ProbeMonitorLogStatus = ProbeMonitorLogStatus.SUCCESS,
        nextAlertAt: Instant? = null,
        alertRepeatCount: Int = 0,
    ) = ProbeEntity().apply {
        id = UUID.randomUUID()
        name = "before"
        interval = 60
        retry = 0
        intervalRetry = 60
        this.enabled = enabled
        status = ProbeMonitorLogStatus.FAILURE
        this.alertedStatus = alertedStatus
        this.nextAlertAt = nextAlertAt
        this.alertRepeatCount = alertRepeatCount
        failingSince = now.minusSeconds(600)
        protocol = ProbeProtocol.TCP
    }

    private fun edit(
        probe: ProbeEntity,
        enabled: Boolean = probe.enabled,
        alertRepeatSeconds: Int = 0,
    ) = StoreProbeDto(
        id = probe.id,
        name = "after",
        interval = 120,
        timeout = 10,
        intervalRetry = 30,
        retry = 3,
        protocol = ProbeProtocol.TCP,
        enabled = enabled,
        description = "desc",
        content = ProbeContent.Tcp(url = "example.org", tcpPort = 443),
        alertRepeatSeconds = alertRepeatSeconds,
        logRetentionDays = 14,
    )

    @Test
    fun `disabling a Probe through an edit closes its incident`() {
        val probe = probe(enabled = true)

        val effects = ProbeLifecycle.applyEdit(probe, edit(probe, enabled = false), now)

        assertTrue(effects.closeOpenIncident)
        assertFalse(probe.enabled)
    }

    @Test
    fun `an edit that keeps the Probe enabled leaves its incident open`() {
        val probe = probe(enabled = true)

        assertFalse(ProbeLifecycle.applyEdit(probe, edit(probe, enabled = true), now).closeOpenIncident)
    }

    @Test
    fun `editing an already disabled Probe does not close anything`() {
        val probe = probe(enabled = false)

        assertFalse(ProbeLifecycle.applyEdit(probe, edit(probe, enabled = false), now).closeOpenIncident)
    }

    @Test
    fun `an edit copies the editable fields and leaves the runtime state alone`() {
        val probe = probe()

        ProbeLifecycle.applyEdit(probe, edit(probe), now)

        assertEquals("after", probe.name)
        assertEquals(120, probe.interval)
        assertEquals(10, probe.timeout)
        assertEquals(30, probe.intervalRetry)
        assertEquals(3, probe.retry)
        assertEquals("desc", probe.description)
        assertEquals(14, probe.logRetentionDays)
        assertEquals("example.org", probe.content!!.get("url").asText())
        assertEquals(ProbeMonitorLogStatus.FAILURE, probe.status, "the status belongs to the worker, not to the edit")
        assertEquals(now.minusSeconds(600), probe.failingSince)
    }

    @Test
    fun `turning the alert repeat off clears the planned reminder`() {
        val probe =
            probe(alertedStatus = ProbeMonitorLogStatus.FAILURE, nextAlertAt = now.plusSeconds(30), alertRepeatCount = 4)

        ProbeLifecycle.applyEdit(probe, edit(probe, alertRepeatSeconds = 0), now)

        assertEquals(0, probe.alertRepeatSeconds)
        assertNull(probe.nextAlertAt)
        assertEquals(0, probe.alertRepeatCount)
    }

    @Test
    fun `turning the alert repeat on for a Probe alerted in failure plans a reminder one interval from now`() {
        val probe = probe(alertedStatus = ProbeMonitorLogStatus.FAILURE)

        ProbeLifecycle.applyEdit(probe, edit(probe, alertRepeatSeconds = 300), now)

        assertEquals(300, probe.alertRepeatSeconds)
        assertEquals(now.plusSeconds(300), probe.nextAlertAt)
    }

    @Test
    fun `changing the alert repeat keeps a reminder already planned`() {
        val planned = now.plusSeconds(42)
        val probe = probe(alertedStatus = ProbeMonitorLogStatus.FAILURE, nextAlertAt = planned, alertRepeatCount = 2)

        ProbeLifecycle.applyEdit(probe, edit(probe, alertRepeatSeconds = 300), now)

        assertEquals(planned, probe.nextAlertAt)
        assertEquals(2, probe.alertRepeatCount)
    }

    @Test
    fun `turning the alert repeat on for a healthy Probe plans no reminder`() {
        val probe = probe(alertedStatus = ProbeMonitorLogStatus.SUCCESS)

        ProbeLifecycle.applyEdit(probe, edit(probe, alertRepeatSeconds = 300), now)

        assertNull(probe.nextAlertAt)
    }

    @Test
    fun `switching a Probe off pauses it, cancels its pending checks and closes its incident`() {
        val probe =
            probe(enabled = true, alertedStatus = ProbeMonitorLogStatus.FAILURE, nextAlertAt = now, alertRepeatCount = 3)

        val effects = ProbeLifecycle.applySwitch(probe, enabled = false, now)

        assertTrue(effects.cancelPendingChecks)
        assertTrue(effects.closeOpenIncident)
        assertFalse(probe.enabled)
        assertEquals(ProbeMonitorLogStatus.PAUSE, probe.status)
        assertEquals(ProbeMonitorLogStatus.PAUSE, probe.alertedStatus)
        assertNull(probe.nextCheckAt)
        assertNull(probe.nextAlertAt)
        assertEquals(0, probe.alertRepeatCount)
        assertNull(probe.failingSince)
    }

    @Test
    fun `switching a Probe on resets it to success and checks it right away`() {
        val probe = probe(enabled = false, alertedStatus = ProbeMonitorLogStatus.FAILURE, alertRepeatCount = 3)

        val effects = ProbeLifecycle.applySwitch(probe, enabled = true, now)

        assertFalse(effects.cancelPendingChecks)
        assertTrue(effects.closeOpenIncident, "the ongoing outage, if any, opens a new incident")
        assertTrue(probe.enabled)
        assertEquals(ProbeMonitorLogStatus.SUCCESS, probe.status)
        assertEquals(ProbeMonitorLogStatus.SUCCESS, probe.alertedStatus)
        assertEquals(now, probe.nextCheckAt)
        assertEquals(0, probe.alertRepeatCount)
        assertNull(probe.failingSince)
    }
}
