package fr.tmenier.databases.probes.model

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class SslCertificateInfo(
    val daysUntilExpiration: Long,
    val expirationDate: Instant,
    val isExpiringSoon: Boolean,
)
