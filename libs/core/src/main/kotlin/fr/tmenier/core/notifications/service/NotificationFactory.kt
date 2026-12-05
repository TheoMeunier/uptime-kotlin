package fr.tmenier.core.notifications.service

import fr.tmenier.databases.notifications.model.NotificationChannel
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.inject.Instance

@ApplicationScoped
class NotificationFactory(
    private val notificationServices: Instance<TypedNotificationInterfaces<*>>,
) {
    fun getNotification(notificationType: NotificationChannel): TypedNotificationInterfaces<*>? =
        notificationServices
            .stream()
            .filter { it.getNotificationType() == notificationType.name }
            .findFirst()
            .orElse(null)
}
