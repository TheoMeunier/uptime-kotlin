package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.requests.RefreshTokenRequest
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

/**
 * Server side logout: the refresh token presented by the client is deleted, so the session
 * cannot be resumed even if the token was copied elsewhere.
 *
 * Deliberately idempotent and silent: an unknown or malformed token yields the same answer as a
 * revoked one, so this endpoint cannot be used to probe which tokens exist.
 */
@ApplicationScoped
class LogoutAction(
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    @Transactional
    fun execute(payload: RefreshTokenRequest) {
        val token = runCatching { UUID.fromString(payload.refreshToken) }.getOrNull() ?: return

        refreshTokenRepository.revokeByRefreshToken(token)
    }
}
