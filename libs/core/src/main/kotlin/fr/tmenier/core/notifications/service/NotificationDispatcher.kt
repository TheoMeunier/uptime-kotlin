package fr.tmenier.core.notifications.service

import fr.tmenier.core.demo.DemoMode
import fr.tmenier.databases.notifications.dtos.NotificationDto
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import java.time.Duration

@ApplicationScoped
class NotificationDispatcher(
    private val notificationFactory: NotificationFactory,
    private val demoMode: DemoMode,
) {
    fun dispatch(
        notification: NotificationDto,
        probe: ProbeDTO,
        result: ProbeResult,
        event: NotificationEvent,
        reminderIndex: Int = 0,
        downtime: Duration? = null,
    ) {
        if (event == NotificationEvent.NONE) return

        if (demoMode.enabled) {
            logger.info { "Demo mode: $event for probe ${probe.id} not sent to ${notification.type} channel ${notification.id}" }
            return
        }

        val handler =
            notificationFactory.getNotification(notification.type)
                ?: throw IllegalArgumentException("Unknown notification handler type: ${notification.type}")

        @Suppress("UNCHECKED_CAST")
        val typedHandler = handler as TypedNotificationInterfaces<Any>

        when (event) {
            NotificationEvent.FAILURE -> typedHandler.sendFailure(notification.content, probe, result)
            NotificationEvent.RECOVERY -> typedHandler.sendSuccess(notification.content, probe, result, downtime)
            NotificationEvent.DEGRADED -> typedHandler.sendDegraded(notification.content, probe, result)
            NotificationEvent.REMINDER -> typedHandler.sendReminder(notification.content, probe, result, reminderIndex)
            NotificationEvent.NONE -> Unit
        }
    }
}
