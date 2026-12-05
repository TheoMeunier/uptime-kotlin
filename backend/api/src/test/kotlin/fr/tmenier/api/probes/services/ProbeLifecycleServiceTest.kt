package fr.tmenier.api.probes.services

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.deployments.QueueFixtures
import fr.tmenier.api.incidents.IncidentFixtures
import fr.tmenier.core.probes.service.ProbeResultService
import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.repositories.ProbeRepository
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.inject.Inject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class ProbeLifecycleServiceTest {
    @Inject
    lateinit var service: ProbeLifecycleService

    @Inject
    lateinit var incidentFixtures: IncidentFixtures

    @Inject
    lateinit var queueFixtures: QueueFixtures

    @Inject
    lateinit var probeResultService: ProbeResultService

    @Inject
    lateinit var probeRepository: ProbeRepository

    private val deleted = mutableListOf<UUID>()
    private val disabled = mutableListOf<UUID>()
    private val t0 = Instant.now().truncatedTo(ChronoUnit.SECONDS)

    @AfterEach
    fun cleanUp() {
        deleted.forEach(incidentFixtures::delete)
        disabled.forEach(queueFixtures::disable)
    }

    @Test
    fun `disabling a Probe through an edit closes its incident as PROBE_DISABLED`() {
        val probe = incidentFixtures.probe().also(deleted::add)
        fail(probe)

        assertTrue(service.edit(editOf(probe, enabled = false), emptyList()))

        val incident = incidentFixtures.incidents(probe).single()
        assertNotNull(incident.endedAt)
        assertEquals(IncidentClosedReason.PROBE_DISABLED, incident.closedReason)
    }

    @Test
    fun `an edit that keeps the Probe enabled leaves its incident open`() {
        val probe = incidentFixtures.probe().also(deleted::add)
        fail(probe)

        assertTrue(service.edit(editOf(probe, enabled = true), emptyList()))

        assertNull(incidentFixtures.incidents(probe).single().endedAt)
    }

    @Test
    fun `switching a Probe off drops its pending checks`() {
        val (probe, _) =
            queueFixtures
                .createTcpProbeQueuedIn(jobRegion = ApiOnlyProfile.REGION, probeRegion = ApiOnlyProfile.REGION, port = 1)
                .also { disabled += it.first }
        assertEquals(1, queueFixtures.queuedChecks(probe).size)

        assertTrue(service.switch(probe, enabled = false))

        assertTrue(queueFixtures.queuedChecks(probe).isEmpty())
    }

    @Test
    fun `an unknown Probe is reported, not created`() {
        val unknown = UUID.randomUUID()

        assertFalse(service.switch(unknown, enabled = true))
        assertFalse(service.edit(editOf(incidentFixtures.probe().also(deleted::add)).copy(id = unknown), emptyList()))
        assertNull(QuarkusTransaction.requiringNew().call { probeRepository.findByIdOrNull(unknown) })
    }

    private fun fail(probe: UUID) {
        probeResultService.saveProbeMonitorLog(
            probeId = probe,
            runAt = t0,
            result = ProbeResult(status = ProbeMonitorLogStatus.FAILURE, responseTime = 1, message = "down", runAt = t0),
        )
        assertNull(incidentFixtures.incidents(probe).single().endedAt, "the failure opened an incident")
    }

    private fun editOf(
        probeId: UUID,
        enabled: Boolean = true,
    ): StoreProbeDto =
        QuarkusTransaction.requiringNew().call {
            val probe = ProbeMapper.toDto(probeRepository.findById(probeId)!!)
            StoreProbeDto(
                id = probe.id,
                name = probe.name,
                interval = probe.interval,
                timeout = probe.timeout,
                intervalRetry = probe.intervalRetry,
                retry = probe.retry,
                protocol = probe.protocol,
                enabled = enabled,
                description = probe.description,
                content = probe.content,
                alertRepeatSeconds = probe.alertRepeatSeconds,
                logRetentionDays = probe.logRetentionDays,
            )
        }
}
