package fr.tmenier.databases.probes.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class ProbeResponseTimesDTO(
    val bucketSeconds: Long,
    val points: List<ProbeResponseTimePointDTO>,
    val current: Long? = null,
    val average: Long? = null,
    val min: Long? = null,
    val max: Long? = null,
)

@RegisterForReflection
data class ProbeResponseTimePointDTO(
    val at: Instant,
    val average: Long,
    val min: Long,
    val max: Long,
)
