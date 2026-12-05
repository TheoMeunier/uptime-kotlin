package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.requests.LoginRequest
import fr.tmenier.api.auth.responses.LoginResponse
import fr.tmenier.api.auth.services.MfaChallengeService
import fr.tmenier.api.auth.services.SessionIssuer
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.exceptions.common.InvalidCredentialsException
import java.util.UUID

@ApplicationScoped
class LoginAction(
    val userRepository: UserRepository,
    val passwordService: BcryptService,
    val sessionIssuer: SessionIssuer,
    val mfaChallengeService: MfaChallengeService,
) {
    private val unknownUserHash: String by lazy {
        passwordService.hashPassword(UUID.randomUUID().toString())
    }

    fun execute(payload: LoginRequest): LoginResponse {
        val user = userRepository.findByEmailOrNull(payload.email)

        if (user == null) {
            passwordService.verifyPassword(payload.password, unknownUserHash)
            throw InvalidCredentialsException()
        }

        if (!passwordService.verifyPassword(payload.password, user.password)) {
            throw InvalidCredentialsException()
        }

        if (user.twoFactorEnabled) {
            return LoginResponse(mfaRequired = true, challengeToken = mfaChallengeService.issue(user.id))
        }

        return sessionIssuer.open(user)
    }
}
