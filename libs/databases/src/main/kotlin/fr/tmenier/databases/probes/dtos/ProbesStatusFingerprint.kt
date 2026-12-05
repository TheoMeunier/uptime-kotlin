package fr.tmenier.databases.probes.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class ProbesStatusFingerprint(
    val enabledProbes: Long,
    val failingProbes: Long,
    val lastProbeUpdateAt: Instant?,
    val logsInWindow: Long,
    val lastLogAt: Instant?,
)
