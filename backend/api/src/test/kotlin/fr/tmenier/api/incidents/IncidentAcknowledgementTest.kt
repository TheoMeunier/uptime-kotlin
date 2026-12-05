package fr.tmenier.api.incidents

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.incidents.actions.AcknowledgeIncidentAction
import fr.tmenier.api.incidents.actions.UpdateIncidentNoteAction
import fr.tmenier.api.incidents.requests.UpdateIncidentNoteRequest
import fr.tmenier.core.probes.service.ProbeResultService
import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus.FAILURE
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus.SUCCESS
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.web.ApiException
import fr.tmenier.platform.web.NotFoundException
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import jakarta.validation.Validator
import jakarta.ws.rs.core.Response
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class IncidentAcknowledgementTest {
    @Inject
    lateinit var probes: IncidentFixtures

    @Inject
    lateinit var fixtures: AcknowledgementFixtures

    @Inject
    lateinit var probeResultService: ProbeResultService

    @Inject
    lateinit var acknowledge: AcknowledgeIncidentAction

    @Inject
    lateinit var updateNote: UpdateIncidentNoteAction

    @Inject
    lateinit var validator: Validator

    private val created = mutableListOf<UUID>()
    private val t0 = Instant.now().truncatedTo(ChronoUnit.SECONDS)

    @AfterEach
    fun cleanUp() = created.forEach(probes::delete)

    @Test
    fun `acknowledging an ongoing incident twice keeps the first acknowledgement`() {
        val probe = probes.probe().also(created::add)
        check(probe, FAILURE, at = t0)
        val incident = probes.incidents(probe).single()

        val first = acknowledge.execute(incident.id, userId = null)
        val again = acknowledge.execute(incident.id, userId = null)

        assertNotNull(first.acknowledgedAt)
        assertEquals(first.acknowledgedAt, again.acknowledgedAt, "the first acknowledgement wins")
    }

    @Test
    fun `a resolved incident can no longer be acknowledged, and an unknown one is not found`() {
        val probe = probes.probe().also(created::add)
        check(probe, FAILURE, at = t0)
        check(probe, SUCCESS, at = t0.plusSeconds(60))
        val incident = probes.incidents(probe).single()

        val closed = assertThrows(ApiException::class.java) { acknowledge.execute(incident.id, userId = null) }
        assertEquals(Response.Status.CONFLICT, closed.httpStatus)
        assertEquals(AcknowledgeIncidentAction.INCIDENT_CLOSED, closed.errorCode)
        assertNull(probes.incidents(probe).single().acknowledgedAt)

        assertThrows(NotFoundException::class.java) { acknowledge.execute(UUID.randomUUID(), userId = null) }
    }

    @Test
    fun `an acknowledged outage gets no reminder, its recovery still closes it, and the next outage is reminded again`() {
        val probe = probes.probe().also(created::add)
        fixtures.repeatAlertsEvery(probe, seconds = 60)

        // Announced at t0, so a reminder is due from t0 + 60 s.
        check(probe, FAILURE, at = t0)
        acknowledge.execute(probes.incidents(probe).single().id, userId = null)
        check(probe, FAILURE, at = t0.plusSeconds(120))
        assertEquals(0, fixtures.alertRepeatCount(probe), "overdue, but acknowledged: no reminder")

        check(probe, SUCCESS, at = t0.plusSeconds(180))
        val resolved = probes.incidents(probe).single()
        assertEquals(t0.plusSeconds(180), resolved.endedAt, "the recovery is announced and closes the incident")
        assertNotNull(resolved.acknowledgedAt, "the acknowledgement stays in the history")

        // A new outage starts unacknowledged.
        check(probe, FAILURE, at = t0.plusSeconds(240))
        check(probe, FAILURE, at = t0.plusSeconds(360))
        assertEquals(1, fixtures.alertRepeatCount(probe), "the next outage is reminded again")
    }

    @Test
    fun `a check closing an incident it read before the acknowledgement keeps the acknowledgement`() {
        val probe = probes.probe().also(created::add)
        check(probe, FAILURE, at = t0)

        fixtures.acknowledgeThenCloseStaleCopy(probe, at = t0.plusSeconds(60))

        val incident = probes.incidents(probe).single()
        assertNotNull(incident.endedAt)
        assertNotNull(incident.acknowledgedAt, "the close must not write the acknowledgement back to null")
    }

    @Test
    fun `the note can be written, changed and cleared, even once the incident is resolved`() {
        val probe = probes.probe().also(created::add)
        check(probe, FAILURE, at = t0)
        check(probe, SUCCESS, at = t0.plusSeconds(60))
        val id = probes.incidents(probe).single().id

        val written = updateNote.execute(id, note("  certificate expired  "))
        assertEquals("certificate expired", written.note)
        assertNotNull(written.noteUpdatedAt)

        assertEquals("renewed at 09:40", updateNote.execute(id, note("renewed at 09:40")).note)
        assertNull(updateNote.execute(id, note("   ")).note, "a blank note clears it")

        assertThrows(NotFoundException::class.java) { updateNote.execute(UUID.randomUUID(), note("lost")) }
    }

    @Test
    fun `a note longer than 2000 characters is refused`() {
        assertTrue(validator.validate(note("x".repeat(2_000))).isEmpty())
        assertEquals(1, validator.validate(note("x".repeat(2_001))).size)
    }

    private fun note(text: String) = UpdateIncidentNoteRequest().apply { note = text }

    private fun check(
        probeId: UUID,
        status: ProbeMonitorLogStatus,
        at: Instant,
    ) {
        probeResultService.saveProbeMonitorLog(
            probeId = probeId,
            runAt = at,
            result = ProbeResult(status = status, responseTime = 1, message = status.name.lowercase(), runAt = at),
        )
    }
}

@ApplicationScoped
class AcknowledgementFixtures(
    private val em: EntityManager,
    private val incidentRepository: IncidentRepository,
) {
    @Transactional
    fun repeatAlertsEvery(
        probeId: UUID,
        seconds: Int,
    ) {
        em.find(ProbeEntity::class.java, probeId).alertRepeatSeconds = seconds
    }

    @Transactional
    fun alertRepeatCount(probeId: UUID): Int = em.find(ProbeEntity::class.java, probeId).alertRepeatCount

    /** A check that read the open incident just before the API acknowledged it, then closes it. */
    @Transactional
    fun acknowledgeThenCloseStaleCopy(
        probeId: UUID,
        at: Instant,
    ) {
        val stale = checkNotNull(incidentRepository.findOpen(probeId))
        incidentRepository.acknowledge(stale.id, by = null, at = at)
        incidentRepository.close(probeId, at, IncidentClosedReason.RECOVERY)
    }
}
