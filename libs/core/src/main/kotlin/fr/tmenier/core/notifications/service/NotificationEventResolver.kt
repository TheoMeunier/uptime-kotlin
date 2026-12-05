package fr.tmenier.core.notifications.service

import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import jakarta.enterprise.context.ApplicationScoped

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
