package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.requests.RefreshTokenRequest
import fr.tmenier.api.auth.services.JwtService
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class LogoutAction(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService,
) {
    @Transactional
    fun execute(payload: RefreshTokenRequest) {
        val token = runCatching { UUID.fromString(payload.refreshToken) }.getOrNull() ?: return

        refreshTokenRepository.revokeByTokenHash(jwtService.hashRefreshToken(token))
    }
}
