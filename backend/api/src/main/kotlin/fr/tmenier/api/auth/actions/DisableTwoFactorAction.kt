package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidCurrentPasswordException
import fr.tmenier.api.auth.exceptions.InvalidTwoFactorCodeException
import fr.tmenier.api.auth.exceptions.TwoFactorCodeAlreadyUsedException
import fr.tmenier.api.auth.exceptions.TwoFactorNotEnabledException
import fr.tmenier.api.auth.requests.DisableTwoFactorRequest
import fr.tmenier.api.auth.services.TwoFactorVerifier
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DisableTwoFactorAction(
    private val userRepository: UserRepository,
    private val passwordService: BcryptService,
    private val verifier: TwoFactorVerifier,
) {
    @Transactional
    fun execute(
        userId: UUID,
        payload: DisableTwoFactorRequest,
    ) {
        val user = userRepository.findById(userId)
        if (user.totpEnabledAt == null) throw TwoFactorNotEnabledException()

        if (!passwordService.verifyPassword(payload.password, user.password)) throw InvalidCurrentPasswordException()
        if (!verifier.accept(user, payload.code, allowRecoveryCode = true)) {
            if (verifier.isReplayedCode(user, payload.code)) throw TwoFactorCodeAlreadyUsedException()
            throw InvalidTwoFactorCodeException()
        }

        verifier.disable(user)
    }
}
