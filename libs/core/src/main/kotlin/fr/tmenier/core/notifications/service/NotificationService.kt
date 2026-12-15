package fr.tmenier.core.notifications.service

import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.notifications.repositories.NotificationTaskRepository
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class NotificationService(
    private val notificationEventResolver: NotificationEventResolver,
    private val notificationTaskRepository: NotificationTaskRepository,
) {
    fun announce(
        probe: ProbeEntity,
        checkTaskId: UUID,
        result: ProbeResult,
        at: Instant,
        outageStart: Instant? = null,
        acknowledged: Boolean = false,
    ): NotificationEvent {
        val announcedStatus = probe.alertedStatus
        val event = notificationEventResolver.resolve(announcedStatus, result.status)

        if (event != NotificationEvent.NONE) {
            val downtime = if (event == NotificationEvent.RECOVERY) OutageWindow.downtime(outageStart, at) else null
            val channels =
                notificationTaskRepository.enqueueDeliveries(
                    probe = probe,
                    checkTaskId = checkTaskId,
                    result = result,
                    event = event,
                    downtime = downtime,
                )
            applyAnnouncedStatus(probe, result.status, at)

            logger.info {
                "Resolved notification transition for Probe Check $checkTaskId: " +
                    "$announcedStatus -> ${result.status}, event=$event, downtime=${downtime?.seconds}s, " +
                    "channels=$channels, " +
                    "nextAlertAt=${probe.nextAlertAt}"
            }
            return event
        }

        val due =
            AlertRepeatPolicy.isDue(
                status = result.status,
                alertedStatus = announcedStatus,
                alertRepeatSeconds = probe.alertRepeatSeconds,
                nextAlertAt = probe.nextAlertAt,
                at = at,
                acknowledged = acknowledged,
            )
        if (!due) return NotificationEvent.NONE

        val reminderIndex = probe.alertRepeatCount + 1
        val channels =
            notificationTaskRepository.enqueueDeliveries(
                probe = probe,
                checkTaskId = checkTaskId,
                result = result,
                event = NotificationEvent.REMINDER,
                reminderIndex = reminderIndex,
            )
        probe.alertRepeatCount = reminderIndex
        probe.nextAlertAt = AlertRepeatPolicy.deadlineAfter(at, probe.alertRepeatSeconds)

        logger.info {
            "Resent alert for Probe Check $checkTaskId: probe=${probe.id} still FAILURE, " +
                "reminder=#$reminderIndex, channels=$channels, nextAlertAt=${probe.nextAlertAt}"
        }
        return NotificationEvent.REMINDER
    }

    private fun applyAnnouncedStatus(
        probe: ProbeEntity,
        announced: ProbeMonitorLogStatus,
        at: Instant,
    ) {
        probe.alertedStatus = announced
        probe.alertRepeatCount = 0
        probe.nextAlertAt =
            if (announced == ProbeMonitorLogStatus.FAILURE) {
                AlertRepeatPolicy.deadlineAfter(at, probe.alertRepeatSeconds)
            } else {
                null
            }
    }
}
