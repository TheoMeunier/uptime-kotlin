package fr.tmenier.api.users.actions

import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.web.ApiException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class DeleteUserAction(
    private val userRepository: UserRepository,
) {
    @Transactional
    fun execute(
        currentUserId: UUID,
        userId: UUID,
    ) {
        if (userId == currentUserId) {
            throw ApiException(OWN_ACCOUNT, "You cannot remove yourself.", Response.Status.CONFLICT)
        }

        val admins = userRepository.lockAdmins()
        val user = userRepository.findByIdOrNull(userId) ?: throw NotFoundException("User not found")

        if (user.role == UserRole.ADMIN && admins.size <= 1) {
            throw ApiException(LAST_ADMIN, "The instance needs at least one admin.", Response.Status.CONFLICT)
        }

        userRepository.delete(userId)
    }

    companion object {
        const val OWN_ACCOUNT = "OWN_ACCOUNT"
        const val LAST_ADMIN = "LAST_ADMIN"
    }
}
