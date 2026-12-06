package fr.tmenier.databases.dashboard.dtos

import java.time.Instant

data class HourlyActivity(
    val hour: Instant,
    val checks: Long,
    val up: Long,
    val down: Long,
    val responseTimeSum: Long,
    val responseTimeCount: Long,
) {
    val averageResponseTime: Double
        get() = if (responseTimeCount == 0L) 0.0 else responseTimeSum.toDouble() / responseTimeCount
}
