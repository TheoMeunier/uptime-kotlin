package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.requests.LoginTotpRequest
import fr.tmenier.api.auth.responses.LoginResponse
import fr.tmenier.api.auth.services.MfaChallengeService
import fr.tmenier.api.auth.services.SessionIssuer
import fr.tmenier.api.auth.services.TwoFactorVerifier
import fr.tmenier.databases.users.mappers.UserMapper
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.exceptions.twofactor.InvalidTwoFactorCodeException
import tmenier.fr.common.exceptions.twofactor.MfaChallengeInvalidException
import java.time.Instant

@ApplicationScoped
class LoginTotpAction(
    private val challengeService: MfaChallengeService,
    private val userRepository: UserRepository,
    private val verifier: TwoFactorVerifier,
    private val sessionIssuer: SessionIssuer,
) {
    fun execute(
        payload: LoginTotpRequest,
        now: Instant = Instant.now(),
    ): LoginResponse {
        val challenge = challengeService.findUsable(payload.challengeToken, now)

        val user = userRepository.findByIdOrNull(challenge.userId)
        if (user == null || user.totpEnabledAt == null) throw MfaChallengeInvalidException()

        challengeService.ensureNotLocked(user.id, now)

        if (!verifier.accept(user, payload.code, allowRecoveryCode = true, now = now)) {
            challengeService.recordFailure(challenge)
            throw InvalidTwoFactorCodeException.atSignIn()
        }

        challengeService.consume(challenge, now)

        return sessionIssuer.open(UserMapper.fromEntity(user))
    }
}
