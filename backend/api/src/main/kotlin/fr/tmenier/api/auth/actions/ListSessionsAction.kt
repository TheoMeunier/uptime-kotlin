package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.responses.SessionResponse
import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@ApplicationScoped
class ListSessionsAction(
    private val jwt: JsonWebToken,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    fun execute(currentSessionId: UUID?): List<SessionResponse> {
        val userId = UUID.fromString(jwt.name)

        return refreshTokenRepository.findActiveByUser(userId).map {
            SessionResponse(
                id = it.id,
                createdAt = it.createdAt,
                lastUsedAt = it.lastUsedAt,
                expiredAt = it.expiredAt,
                userAgent = it.userAgent,
                ipAddress = it.ipAddress,
                current = it.id == currentSessionId,
            )
        }
    }
}
