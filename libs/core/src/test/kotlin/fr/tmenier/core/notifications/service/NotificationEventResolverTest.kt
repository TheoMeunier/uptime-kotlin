package fr.tmenier.core.notifications.service

import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NotificationEventResolverTest {
    private val resolver = NotificationEventResolver()

    @Test
    fun `only confirmed failure and recovery transitions notify`() {
        val expected =
            mapOf(
                (ProbeMonitorLogStatus.SUCCESS to ProbeMonitorLogStatus.WARNING) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.WARNING to ProbeMonitorLogStatus.WARNING) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.WARNING to ProbeMonitorLogStatus.SUCCESS) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.WARNING to ProbeMonitorLogStatus.FAILURE) to NotificationEvent.FAILURE,
                (ProbeMonitorLogStatus.SUCCESS to ProbeMonitorLogStatus.FAILURE) to NotificationEvent.FAILURE,
                (ProbeMonitorLogStatus.FAILURE to ProbeMonitorLogStatus.FAILURE) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.FAILURE to ProbeMonitorLogStatus.SUCCESS) to NotificationEvent.RECOVERY,
            )

        expected.forEach { (transition, event) ->
            assertEquals(event, resolver.resolve(transition.first, transition.second))
        }
    }

    @Test
    fun `degraded transitions notify without opening incidents`() {
        val expected =
            mapOf(
                (ProbeMonitorLogStatus.SUCCESS to ProbeMonitorLogStatus.DEGRADED) to NotificationEvent.DEGRADED,
                (ProbeMonitorLogStatus.DEGRADED to ProbeMonitorLogStatus.DEGRADED) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.DEGRADED to ProbeMonitorLogStatus.WARNING) to NotificationEvent.NONE,
                (ProbeMonitorLogStatus.DEGRADED to ProbeMonitorLogStatus.SUCCESS) to NotificationEvent.RECOVERY,
                (ProbeMonitorLogStatus.DEGRADED to ProbeMonitorLogStatus.FAILURE) to NotificationEvent.FAILURE,
                (ProbeMonitorLogStatus.FAILURE to ProbeMonitorLogStatus.DEGRADED) to NotificationEvent.RECOVERY,
            )

        expected.forEach { (transition, event) ->
            assertEquals(event, resolver.resolve(transition.first, transition.second), "$transition")
        }
    }
}
