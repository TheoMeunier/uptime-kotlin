package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class ProbeUptimeBarDto(
    val probeId: UUID,
    val uptimePercent: Double?,
    val buckets: List<UptimeBucketDto>,
)
