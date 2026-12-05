package fr.tmenier.core.probes.execution

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class ProbeJob(
    val probeId: UUID,
    val scheduledAt: Instant,
)
