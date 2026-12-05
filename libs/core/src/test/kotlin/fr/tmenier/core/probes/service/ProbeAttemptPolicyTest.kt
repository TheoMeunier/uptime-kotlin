package fr.tmenier.core.probes.service

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ProbeAttemptPolicyTest {
    @Test
    fun `retry count is additional to the initial attempt`() {
        assertEquals(
            ProbeMonitorLogStatus.WARNING,
            ProbeAttemptPolicy.durableStatus(
                resultStatus = ProbeMonitorLogStatus.WARNING,
                currentStatus = ProbeMonitorLogStatus.SUCCESS,
                attemptNumber = 3,
                retryCount = 3,
            ),
        )
        assertEquals(
            ProbeMonitorLogStatus.FAILURE,
            ProbeAttemptPolicy.durableStatus(
                resultStatus = ProbeMonitorLogStatus.WARNING,
                currentStatus = ProbeMonitorLogStatus.WARNING,
                attemptNumber = 4,
                retryCount = 3,
            ),
        )
    }

    @Test
    fun `probe already in failure does not start retries`() {
        assertEquals(
            ProbeMonitorLogStatus.FAILURE,
            ProbeAttemptPolicy.durableStatus(
                resultStatus = ProbeMonitorLogStatus.WARNING,
                currentStatus = ProbeMonitorLogStatus.FAILURE,
                attemptNumber = 1,
                retryCount = 3,
            ),
        )
    }

    @Test
    fun `success always restores success`() {
        assertEquals(
            ProbeMonitorLogStatus.SUCCESS,
            ProbeAttemptPolicy.durableStatus(
                resultStatus = ProbeMonitorLogStatus.SUCCESS,
                currentStatus = ProbeMonitorLogStatus.WARNING,
                attemptNumber = 2,
                retryCount = 3,
            ),
        )
    }

    @Test
    fun `degraded is confirmed by retries, then kept`() {
        fun durable(
            current: ProbeMonitorLogStatus,
            attempt: Int,
        ) = ProbeAttemptPolicy.durableStatus(ProbeMonitorLogStatus.DEGRADED, current, attempt, retryCount = 2)

        assertEquals(ProbeMonitorLogStatus.WARNING, durable(ProbeMonitorLogStatus.SUCCESS, attempt = 1))
        assertEquals(ProbeMonitorLogStatus.WARNING, durable(ProbeMonitorLogStatus.WARNING, attempt = 2))
        assertEquals(ProbeMonitorLogStatus.DEGRADED, durable(ProbeMonitorLogStatus.WARNING, attempt = 3))
        assertEquals(ProbeMonitorLogStatus.DEGRADED, durable(ProbeMonitorLogStatus.DEGRADED, attempt = 1))
        assertEquals(ProbeMonitorLogStatus.DEGRADED, durable(ProbeMonitorLogStatus.FAILURE, attempt = 1))
    }

    @Test
    fun `a degraded probe that fails goes through retries before failure`() {
        assertEquals(
            ProbeMonitorLogStatus.WARNING,
            ProbeAttemptPolicy.durableStatus(ProbeMonitorLogStatus.FAILURE, ProbeMonitorLogStatus.DEGRADED, attemptNumber = 1, retryCount = 1),
        )
        assertEquals(
            ProbeMonitorLogStatus.FAILURE,
            ProbeAttemptPolicy.durableStatus(ProbeMonitorLogStatus.FAILURE, ProbeMonitorLogStatus.WARNING, attemptNumber = 2, retryCount = 1),
        )
    }
}
