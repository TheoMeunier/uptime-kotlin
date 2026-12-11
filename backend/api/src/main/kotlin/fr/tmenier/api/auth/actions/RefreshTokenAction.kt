package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.exceptions.InvalidCredentialsException
import fr.tmenier.api.auth.requests.RefreshTokenRequest
import fr.tmenier.api.auth.responses.LoginResponse
import fr.tmenier.api.auth.services.JwtService
import fr.tmenier.api.auth.services.SessionContextService
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock
import java.util.UUID

@ApplicationScoped
class RefreshTokenAction(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService,
    private val sessionContextService: SessionContextService,
    private val clock: Clock,
) {
    @Transactional
    fun execute(payload: RefreshTokenRequest): LoginResponse {
        val submittedToken =
            runCatching { UUID.fromString(payload.refreshToken) }
                .getOrElse { throw InvalidCredentialsException() }

        val rt = refreshTokenRepository.findByTokenHash(jwtService.hashRefreshToken(submittedToken)) ?: throw InvalidCredentialsException()

        val now = clock.instant()

        if (rt.expiredAt.isBefore(now)) {
            refreshTokenRepository.revokeById(rt.id)
            throw InvalidCredentialsException()
        }

        val newRefreshToken = jwtService.generateRefreshToken()
        val token = jwtService.generateJwt(rt.user.id, rt.user.name, rt.user.email, rt.user.role, rt.user.mustChangePassword, rt.id)

        val rotated =
            refreshTokenRepository.rotateRefreshToken(
                rt.id,
                rt.tokenHash,
                jwtService.hashRefreshToken(newRefreshToken),
                now,
                sessionContextService.userAgent() ?: rt.userAgent,
                sessionContextService.ipAddress() ?: rt.ipAddress,
            )

        if (!rotated) throw InvalidCredentialsException()

        return LoginResponse(
            token,
            newRefreshToken.toString(),
            rt.id.toString(),
        )
    }
}
