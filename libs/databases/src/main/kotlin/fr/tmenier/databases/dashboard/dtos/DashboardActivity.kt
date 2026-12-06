package fr.tmenier.databases.dashboard.dtos

data class DashboardActivity(
    val hours: List<HourlyActivity>,
) {
    fun responseMetrics(): ResponseMetrics24h {
        val sum = hours.sumOf { it.responseTimeSum }
        val count = hours.sumOf { it.responseTimeCount }
        return ResponseMetrics24h(
            avgResponseTimeMs = if (count == 0L) 0.0 else sum.toDouble() / count,
            countChecks24h = hours.sumOf { it.checks },
        )
    }

    fun latencySparkline(): List<SparklinePoint> = hours.map { SparklinePoint(bucket = it.hour, value = it.averageResponseTime) }

    fun incidentBars(): List<IncidentBar> = hours.map { IncidentBar(hour = it.hour, upCount = it.up, downCount = it.down) }

    fun checksSparkline(): List<SparklinePoint> = hours.map { SparklinePoint(bucket = it.hour, value = it.checks.toDouble()) }
}
