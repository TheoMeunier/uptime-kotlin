package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidTwoFactorCodeException
import fr.tmenier.api.auth.exceptions.TwoFactorCodeAlreadyUsedException
import fr.tmenier.api.auth.exceptions.TwoFactorNotEnabledException
import fr.tmenier.api.auth.requests.RegenerateRecoveryCodesRequest
import fr.tmenier.api.auth.responses.RecoveryCodesResponse
import fr.tmenier.api.auth.services.TwoFactorVerifier
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class RegenerateRecoveryCodesAction(
    private val userRepository: UserRepository,
    private val verifier: TwoFactorVerifier,
) {
    @Transactional
    fun execute(
        userId: UUID,
        payload: RegenerateRecoveryCodesRequest,
    ): RecoveryCodesResponse {
        val user = userRepository.findById(userId)
        if (user.totpEnabledAt == null) throw TwoFactorNotEnabledException()

        if (!verifier.accept(user, payload.code, allowRecoveryCode = false)) {
            if (verifier.isReplayedCode(user, payload.code)) throw TwoFactorCodeAlreadyUsedException()
            throw InvalidTwoFactorCodeException()
        }

        return RecoveryCodesResponse(verifier.regenerateRecoveryCodes(user))
    }
}
