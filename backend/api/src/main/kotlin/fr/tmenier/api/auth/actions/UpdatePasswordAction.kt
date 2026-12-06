package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.extensions.sessionId
import fr.tmenier.api.auth.requests.UpdatePasswordRequest
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@ApplicationScoped
class UpdatePasswordAction(
    private val jwt: JsonWebToken,
    private val passwordService: BcryptService,
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    @Transactional
    fun execute(payload: UpdatePasswordRequest) {
        val userId = UUID.fromString(jwt.name)

        if (payload.password != payload.passwordConfirmation) {
            throw BadRequestException("Passwords do not match")
        }

        val user = userRepository.findById(userId)

        if (!passwordService.verifyPassword(payload.currentPassword, user.password)) {
            throw BadRequestException("Current password is incorrect")
        }

        if (payload.currentPassword == payload.password) {
            throw BadRequestException("New password must be different from the current password")
        }

        val password = passwordService.hashPassword(payload.password)
        userRepository.updatePassword(userId, password)

        refreshTokenRepository.revokeAllForUserExcept(userId, jwt.sessionId())
    }
}
