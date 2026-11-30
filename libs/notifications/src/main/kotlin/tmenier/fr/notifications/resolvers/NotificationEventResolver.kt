package tmenier.fr.notifications.resolvers

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.notifications.NotificationEvent

@ApplicationScoped
class NotificationEventResolver {
    fun resolve(
        previousStatus: ProbeMonitorLogStatus,
        newStatus: ProbeMonitorLogStatus,
    ): NotificationEvent =
        when {
            previousStatus == newStatus -> {
                NotificationEvent.NONE
            }

            newStatus == ProbeMonitorLogStatus.FAILURE -> {
                NotificationEvent.FAILURE
            }

            previousStatus == ProbeMonitorLogStatus.FAILURE && newStatus.isAvailable -> {
                NotificationEvent.RECOVERY
            }

            previousStatus == ProbeMonitorLogStatus.DEGRADED && newStatus == ProbeMonitorLogStatus.SUCCESS -> {
                NotificationEvent.RECOVERY
            }

            previousStatus != ProbeMonitorLogStatus.DEGRADED && newStatus == ProbeMonitorLogStatus.DEGRADED -> {
                NotificationEvent.DEGRADED
            }

            else -> {
                NotificationEvent.NONE
            }
        }
}
