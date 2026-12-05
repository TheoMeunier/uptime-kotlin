package tmenier.fr.twofactor.actions

import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.exceptions.common.InvalidCurrentPasswordException
import tmenier.fr.common.exceptions.twofactor.InvalidTwoFactorCodeException
import tmenier.fr.common.exceptions.twofactor.TwoFactorAlreadyEnabledException
import tmenier.fr.common.exceptions.twofactor.TwoFactorSetupRequiredException
import tmenier.fr.databases.repositories.RefreshTokenRepository
import tmenier.fr.twofactor.dtos.requests.EnableTwoFactorRequest
import tmenier.fr.twofactor.dtos.responses.RecoveryCodesResponse
import tmenier.fr.twofactor.services.TwoFactorVerifier
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class EnableTwoFactorAction(
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val passwordService: BcryptService,
    private val verifier: TwoFactorVerifier,
) {
    fun execute(
        userId: UUID,
        currentSessionId: UUID?,
        payload: EnableTwoFactorRequest,
        now: Instant = Instant.now(),
    ): RecoveryCodesResponse {
        val user = userRepository.findById(userId)
        if (user.totpEnabledAt != null) throw TwoFactorAlreadyEnabledException()
        if (user.totpSecret == null) throw TwoFactorSetupRequiredException()

        if (!passwordService.verifyPassword(payload.password, user.password)) throw InvalidCurrentPasswordException()

        val step = verifier.matchingStep(user, payload.code, now) ?: throw InvalidTwoFactorCodeException()

        userRepository.enableTwoFactor(user, step, now)
        val codes = verifier.regenerateRecoveryCodes(user)
        refreshTokenRepository.revokeAllForUserExcept(userId, currentSessionId)

        return RecoveryCodesResponse(codes)
    }
}
