package fr.tmenier.databases.maintenances.dtos

import java.time.Instant

data class MaintenanceStatusFingerprint(
    val occurrences: Long,
    val visibleOccurrences: Long,
    val runningOccurrences: Long,
    val lastWindowUpdateAt: Instant?,
)
