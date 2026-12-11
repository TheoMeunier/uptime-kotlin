package fr.tmenier.api.auth.services

import fr.tmenier.api.auth.responses.LoginResponse
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import fr.tmenier.databases.users.dtos.UserDto
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock

@ApplicationScoped
class SessionIssuer(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService,
    private val sessionContextService: SessionContextService,
    private val clock: Clock,
) {
    @Transactional
    fun open(user: UserDto): LoginResponse {
        val refreshToken = jwtService.generateRefreshToken()
        val sessionId =
            refreshTokenRepository.storeRefreshToken(
                jwtService.hashRefreshToken(refreshToken),
                user,
                clock.instant(),
                sessionContextService.userAgent(),
                sessionContextService.ipAddress(),
            )

        return LoginResponse(
            token = jwtService.generateJwt(user.id, user.name, user.email, user.role, user.mustChangePassword, sessionId),
            refreshToken = refreshToken.toString(),
            sessionId = sessionId.toString(),
        )
    }
}
