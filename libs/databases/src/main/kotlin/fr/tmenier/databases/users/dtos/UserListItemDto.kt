package fr.tmenier.databases.users.dtos

import fr.tmenier.databases.users.model.UserRole
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class UserListItemDto(
    val id: UUID,
    val name: String,
    val email: String,
    val role: UserRole,
    val createdAt: Instant,
    val current: Boolean,
    val mustChangePassword: Boolean = false,
    val twoFactorEnabled: Boolean = false,
)
