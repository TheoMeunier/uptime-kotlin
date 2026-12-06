package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidCurrentPasswordException
import fr.tmenier.api.auth.exceptions.InvalidTwoFactorCodeException
import fr.tmenier.api.auth.exceptions.TwoFactorAlreadyEnabledException
import fr.tmenier.api.auth.exceptions.TwoFactorSetupRequiredException
import fr.tmenier.api.auth.requests.EnableTwoFactorRequest
import fr.tmenier.api.auth.responses.RecoveryCodesResponse
import fr.tmenier.api.auth.services.TwoFactorVerifier
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class EnableTwoFactorAction(
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val passwordService: BcryptService,
    private val verifier: TwoFactorVerifier,
) {
    @Transactional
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
