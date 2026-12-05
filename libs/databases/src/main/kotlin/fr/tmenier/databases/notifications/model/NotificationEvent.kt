package fr.tmenier.databases.notifications.model

enum class NotificationEvent {
    FAILURE,
    RECOVERY,
    REMINDER,
    NONE,

    DEGRADED,
}
