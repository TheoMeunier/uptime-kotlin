package fr.tmenier.api.users.actions

import fr.tmenier.api.auth.exceptions.OwnTwoFactorException
import fr.tmenier.api.auth.exceptions.TwoFactorNotEnabledException
import fr.tmenier.api.auth.services.TwoFactorVerifier
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DisableUserTwoFactorAction(
    private val userRepository: UserRepository,
    private val verifier: TwoFactorVerifier,
) {
    @Transactional
    fun execute(
        currentUserId: UUID,
        userId: UUID,
    ) {
        if (userId == currentUserId) throw OwnTwoFactorException()

        val user = userRepository.findByIdOrNull(userId) ?: throw NotFoundException("User not found")
        if (user.totpEnabledAt == null && user.totpSecret == null) throw TwoFactorNotEnabledException()

        verifier.disable(user)
    }
}
