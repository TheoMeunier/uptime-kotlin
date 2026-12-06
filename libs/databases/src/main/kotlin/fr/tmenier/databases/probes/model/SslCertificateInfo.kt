package fr.tmenier.databases.probes.model

import java.time.Instant

data class SslCertificateInfo(
    val daysUntilExpiration: Long,
    val expirationDate: Instant,
    val isExpiringSoon: Boolean,
)
