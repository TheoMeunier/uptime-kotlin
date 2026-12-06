package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.QueueJobStatus
import java.time.Instant
import java.util.UUID

data class ProbeCheckTaskDto(
    val id: UUID,
    val probeId: UUID,
    val region: String,
    val attemptNumber: Int,
    val status: QueueJobStatus,
    val scheduledAt: Instant,
    val availableAt: Instant,
    val claimedBy: String? = null,
    val leaseUntil: Instant? = null,
    val deliveryAttempts: Int = 0,
    val maxDeliveryAttempts: Int = 5,
    val previousFailedAt: Instant? = null,
    val resultMessage: String? = null,
    val createdAt: Instant,
)
