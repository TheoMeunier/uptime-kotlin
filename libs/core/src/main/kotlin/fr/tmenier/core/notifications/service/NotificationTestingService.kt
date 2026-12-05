package fr.tmenier.core.notifications.service

import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class NotificationTestingService(
    private val notificationFactory: NotificationFactory,
) {
    fun test(notificationTesting: NotificationTestingDto): NotificationTestResult {
        val handler =
            notificationFactory.getNotification(notificationTesting.type)
                ?: return NotificationTestResult.Failure("Unknown notification type: ${notificationTesting.type}")

        @Suppress("UNCHECKED_CAST")
        val typedHandler = handler as TypedNotificationInterfaces<Any>

        return try {
            typedHandler.sendTest(notificationTesting.content)
            NotificationTestResult.Success
        } catch (e: Exception) {
            logger.error(e) { "Failed send test notification: ${e.message}" }
            NotificationTestResult.Failure(e.message ?: "Failed send test notification")
        }
    }
}
