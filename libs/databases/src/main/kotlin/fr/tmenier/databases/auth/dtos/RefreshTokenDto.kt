package fr.tmenier.databases.auth.dtos

import fr.tmenier.databases.users.dtos.UserDto
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class RefreshTokenDto(
    val id: UUID,
    val token: UUID,
    val expiredAt: Instant,
    val user: UserDto,
    val createdAt: Instant,
    val lastUsedAt: Instant? = null,
    val userAgent: String? = null,
    val ipAddress: String? = null,
)
