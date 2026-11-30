package tmenier.fr.schedulers.templates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.DockerServiceInspector
import tmenier.fr.schedulers.services.DockerServiceState
import java.time.Instant
import java.util.UUID

class ProbeProtocolDockerServiceTest {
    private val executor = ProbeProtocolDockerService(DockerServiceInspector { _, _ -> error("unused") })

    @Test
    fun `computes the required replicas, rounding up`() {
        assertEquals(3, ProbeProtocolDockerService.requiredReplicas(3, 100))
        assertEquals(2, ProbeProtocolDockerService.requiredReplicas(3, 50))
        assertEquals(1, ProbeProtocolDockerService.requiredReplicas(3, 1))
        assertEquals(7, ProbeProtocolDockerService.requiredReplicas(10, 61))
    }

    @Test
    fun `is up when every replica runs, without stale task errors`() {
        val evaluation = executor.evaluate(state(running = 3, lastTaskError = "old failure"), 100)

        assertTrue(evaluation.available)
        assertEquals("Service web is up: 3/3 replicas running", evaluation.message)
    }

    @Test
    fun `is degraded but available above the threshold`() {
        val evaluation = executor.evaluate(state(running = 2, pending = mapOf("starting" to 1)), 50)

        assertTrue(evaluation.available)
        assertEquals("Service web is degraded: 2/3 replicas running (threshold 50%, 2 required) - 1 starting", evaluation.message)
    }

    @Test
    fun `fails below the threshold`() {
        val evaluation = executor.evaluate(state(running = 2, lastTaskError = "no suitable node"), 100)

        assertFalse(evaluation.available)
        assertEquals(
            "Service web is down: 2/3 replicas running, below the 100% threshold (3 required) - last task error: no suitable node",
            evaluation.message,
        )
    }

    @Test
    fun `is down when nothing runs or the service is scaled to zero`() {
        val down = executor.evaluate(state(running = 0, pending = mapOf("pending" to 3)), 1)
        assertFalse(down.available)
        assertEquals("Service web is down: 0/3 replicas running - 3 pending", down.message)

        val scaledDown = executor.evaluate(state(desired = 0, running = 0), 100)
        assertFalse(scaledDown.available)
        assertEquals("Service web is down: scaled to 0 replicas", scaledDown.message)
    }

    @Test
    fun `uses tasks wording for global services and mentions blocked updates`() {
        val evaluation = executor.evaluate(state(global = true, desired = 4, running = 3, updateState = "paused"), 100)

        assertEquals("Service web is down: 3/4 tasks running, below the 100% threshold (4 required) - update paused", evaluation.message)
    }

    @Test
    fun `returns degraded above the threshold, warning then failure below`() {
        assertEquals(ProbeMonitorLogStatus.WARNING, run(state(running = 1), isLastAttempt = false).status)
        assertEquals(ProbeMonitorLogStatus.FAILURE, run(state(running = 1), isLastAttempt = true).status)
        assertEquals(ProbeMonitorLogStatus.SUCCESS, run(state(running = 3), isLastAttempt = true).status)
        assertEquals(ProbeMonitorLogStatus.DEGRADED, run(state(running = 2), isLastAttempt = false, minAvailablePercent = 50).status)
    }

    @Test
    fun `reports inspection errors`() {
        val result =
            ProbeProtocolDockerService(DockerServiceInspector { _, _ -> throw IllegalStateException("service \"web\" not found") })
                .execute(probe(), content(), isLastAttempt = true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.startsWith("Docker service check failed:"), result.message)
    }

    private fun run(
        state: DockerServiceState,
        isLastAttempt: Boolean,
        minAvailablePercent: Int = 100,
    ) = ProbeProtocolDockerService(DockerServiceInspector { _, _ -> state })
        .execute(probe(), content().copy(minAvailablePercent = minAvailablePercent), isLastAttempt)

    private fun state(
        desired: Int = 3,
        running: Int,
        global: Boolean = false,
        pending: Map<String, Int> = emptyMap(),
        lastTaskError: String? = null,
        updateState: String? = null,
    ) = DockerServiceState("web", global, desired, running, pending, lastTaskError, updateState)

    private fun content() = ProbeContent.DockerService(serviceName = "web")

    private fun probe() =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "Swarm test",
            interval = 60,
            timeout = 5,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.DOCKER_SERVICE,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content(),
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
