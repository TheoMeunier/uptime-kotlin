package fr.tmenier.databases.users.dtos

import fr.tmenier.databases.users.model.UserRole
import java.time.Instant
import java.util.UUID

data class UserDto(
    val id: UUID,
    val name: String,
    val email: String,
    val password: String,
    val createdAt: Instant? = null,
    val role: UserRole = UserRole.ADMIN,
    val mustChangePassword: Boolean = false,
    val twoFactorEnabled: Boolean = false,
)
