package fr.tmenier.core.notifications.exceptions

import java.time.Duration

class NotificationRateLimitedException(
    message: String,
    val retryAfter: Duration,
) : RuntimeException(message)
