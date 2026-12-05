package fr.tmenier.api.auth.services

import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.context.control.ActivateRequestContext
import java.util.UUID

data class AccountAccess(
    val role: UserRole,
    val mustChangePassword: Boolean,
)

@ApplicationScoped
class UserRoleLookup(
    private val userRepository: UserRepository,
) {
    @ActivateRequestContext
    fun accessOf(userId: UUID): AccountAccess? = userRepository.findByIdOrNull(userId)?.let { AccountAccess(it.role, it.mustChangePassword) }
}
