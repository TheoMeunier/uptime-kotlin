package fr.tmenier.api.auth.actions

import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@ApplicationScoped
class RevokeSessionAction(
    private val jwt: JsonWebToken,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    fun execute(sessionId: UUID) {
        val userId = UUID.fromString(jwt.name)

        // Scoped to the caller: a session id belonging to somebody else is reported as unknown.
        if (!refreshTokenRepository.revokeByIdForUser(sessionId, userId)) {
            throw NotFoundException("Session not found")
        }
    }
}
