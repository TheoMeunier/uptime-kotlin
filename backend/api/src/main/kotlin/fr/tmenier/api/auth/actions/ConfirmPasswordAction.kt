package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidCurrentPasswordException
import fr.tmenier.api.auth.requests.ConfirmPasswordRequest
import fr.tmenier.api.auth.services.PasswordConfirmationService
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.jboss.logging.Logger
import java.util.UUID

@ApplicationScoped
class ConfirmPasswordAction(
    private val userRepository: UserRepository,
    private val passwordService: BcryptService,
    private val passwordConfirmationService: PasswordConfirmationService,
) {
    private val log = Logger.getLogger(ConfirmPasswordAction::class.java)

    @Transactional
    fun execute(
        userId: UUID,
        sessionId: UUID?,
        payload: ConfirmPasswordRequest,
        ipAddress: String?,
    ) {
        if (sessionId == null) throw BadRequestException("This access token is not tied to a session: sign in again.")

        val user = userRepository.findById(userId)

        if (!passwordService.verifyPassword(payload.password, user.password)) {
            log.warnf("Password confirmation refused for user %s (%s) from %s", user.id, user.email, ipAddress ?: "unknown")
            throw InvalidCurrentPasswordException()
        }

        if (!passwordConfirmationService.confirm(userId, sessionId)) {
            throw BadRequestException("This session no longer exists: sign in again.")
        }
    }
}
