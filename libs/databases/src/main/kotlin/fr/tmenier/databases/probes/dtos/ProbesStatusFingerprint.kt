package fr.tmenier.databases.probes.dtos

import java.time.Instant

data class ProbesStatusFingerprint(
    val enabledProbes: Long,
    val failingProbes: Long,
    val lastProbeUpdateAt: Instant?,
    val logsInWindow: Long,
    val lastLogAt: Instant?,
)
