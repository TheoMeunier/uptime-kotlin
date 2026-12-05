package fr.tmenier.databases.dashboard.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class IncidentBar(
    val hour: Instant,
    val upCount: Long,
    val downCount: Long,
)
