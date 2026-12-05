package fr.tmenier.databases.maintenances.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class MaintenanceStatusFingerprint(
    val occurrences: Long,
    val visibleOccurrences: Long,
    val runningOccurrences: Long,
    val lastWindowUpdateAt: Instant?,
)
