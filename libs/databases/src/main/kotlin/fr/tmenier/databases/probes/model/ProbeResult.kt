package fr.tmenier.databases.probes.model

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class ProbeResult(
    val status: ProbeMonitorLogStatus,
    val responseTime: Long,
    val message: String,
    val runAt: Instant,
    val statusCode: Int? = null,
    val responseBody: String? = null,
    val tlsExpiresAt: Instant? = null,
    val tlsCheckedAt: Instant? = null,
)
