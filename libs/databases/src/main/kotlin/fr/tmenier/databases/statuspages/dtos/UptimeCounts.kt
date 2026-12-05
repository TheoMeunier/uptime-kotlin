package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class UptimeCounts(
    val total: Long,
    val successes: Long,
    val lastSuccessAt: Instant?,
) {
    val percent: Double get() = if (total == 0L) 100.0 else successes * 100.0 / total
}
