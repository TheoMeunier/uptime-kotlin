package fr.tmenier.databases.notifications.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class UpdateNotificationQueueDto(
    val id: UUID,
    val status: String,
    val errorMessage: String,
    val attemptCount: Int,
    val maxAttempts: Int,
    val nextAttemptAt: Instant?,
)
