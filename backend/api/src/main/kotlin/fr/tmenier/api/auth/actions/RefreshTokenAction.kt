package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidCredentialsException
import fr.tmenier.api.auth.requests.RefreshTokenRequest
import fr.tmenier.api.auth.responses.LoginResponse
import fr.tmenier.api.auth.services.JwtService
import fr.tmenier.api.auth.services.SessionContextService
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class RefreshTokenAction(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService,
    private val sessionContextService: SessionContextService,
) {
    @Transactional
    fun execute(payload: RefreshTokenRequest): LoginResponse {
        val submittedToken =
            runCatching { UUID.fromString(payload.refreshToken) }
                .getOrElse { throw InvalidCredentialsException() }

        val rt = refreshTokenRepository.findByRefreshToken(submittedToken) ?: throw InvalidCredentialsException()

        if (rt.expiredAt.isBefore(Instant.now())) {
            refreshTokenRepository.revokeByRefreshToken(rt.token)
            throw InvalidCredentialsException()
        }

        val newRefreshToken = jwtService.generateRefreshToken()
        val token = jwtService.generateJwt(rt.user.id, rt.user.name, rt.user.email, rt.user.role, rt.user.mustChangePassword, rt.id)

        refreshTokenRepository.rotateRefreshToken(
            rt.id,
            newRefreshToken,
            sessionContextService.userAgent() ?: rt.userAgent,
            sessionContextService.ipAddress() ?: rt.ipAddress,
        )

        return LoginResponse(
            token,
            newRefreshToken.toString(),
            rt.id.toString(),
        )
    }
}
