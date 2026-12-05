package fr.tmenier.core.notifications.service

import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.model.NotificationChannel
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class NotificationTestingDto(
    val type: NotificationChannel,
    val content: NotificationContent,
)

@RegisterForReflection
sealed class NotificationTestResult {
    object Success : NotificationTestResult()

    data class Failure(
        val message: String,
    ) : NotificationTestResult()
}
