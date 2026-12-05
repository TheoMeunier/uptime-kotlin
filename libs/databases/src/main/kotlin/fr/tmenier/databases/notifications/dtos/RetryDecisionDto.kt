package fr.tmenier.databases.notifications.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class RetryDecisionDto(
    val status: String,
    val attemptCount: Int,
    val nextAttemptAt: Instant?,
)
