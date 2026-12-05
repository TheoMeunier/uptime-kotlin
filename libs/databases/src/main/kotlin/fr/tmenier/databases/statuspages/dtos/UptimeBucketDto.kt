package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class UptimeBucketDto(
    val startsAt: Instant,
    val endsAt: Instant,
    val total: Long,
    val successes: Long,
    val failures: Long,
    val warnings: Long,
    val maintenance: Long,
    val degraded: Long = 0,
)
