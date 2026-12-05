package tmenier.fr.twofactor.actions

import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.exceptions.common.InvalidCurrentPasswordException
import tmenier.fr.common.exceptions.twofactor.InvalidTwoFactorCodeException
import tmenier.fr.common.exceptions.twofactor.TwoFactorCodeAlreadyUsedException
import tmenier.fr.common.exceptions.twofactor.TwoFactorNotEnabledException
import tmenier.fr.twofactor.dtos.requests.DisableTwoFactorRequest
import tmenier.fr.twofactor.services.TwoFactorVerifier
import java.util.UUID

@ApplicationScoped
class DisableTwoFactorAction(
    private val userRepository: UserRepository,
    private val passwordService: BcryptService,
    private val verifier: TwoFactorVerifier,
) {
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
