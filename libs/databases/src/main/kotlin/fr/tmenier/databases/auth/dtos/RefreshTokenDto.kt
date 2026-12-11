package fr.tmenier.databases.auth.dtos

import fr.tmenier.databases.users.dtos.UserDto
import java.time.Instant
import java.util.UUID

data class RefreshTokenDto(
    val id: UUID,
    val tokenHash: String,
    val expiredAt: Instant,
    val user: UserDto,
    val createdAt: Instant,
    val lastUsedAt: Instant? = null,
    val userAgent: String? = null,
    val ipAddress: String? = null,
)
