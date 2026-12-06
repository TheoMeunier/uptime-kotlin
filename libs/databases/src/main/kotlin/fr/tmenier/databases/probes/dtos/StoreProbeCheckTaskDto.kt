package fr.tmenier.databases.probes.dtos

import java.time.Instant
import java.util.UUID

data class StoreProbeCheckTaskDto(
    val probeId: UUID,
    val region: String,
    val attemptNumber: Int,
    val scheduleAt: Instant,
    val availableAt: Instant,
    val previousFailedAt: Instant? = null,
)
