package fr.tmenier.databases.statuspages.dtos

import java.time.LocalDateTime
import java.util.UUID

data class UptimeBucketRow(
    val probeId: UUID,
    val localStart: LocalDateTime,
    val total: Long,
    val successes: Long,
    val failures: Long,
    val warnings: Long,
    val maintenance: Long,
    val degraded: Long = 0,
)
