package fr.tmenier.databases.dashboard.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class SparklinePoint(
    val bucket: Instant,
    val value: Double,
)
