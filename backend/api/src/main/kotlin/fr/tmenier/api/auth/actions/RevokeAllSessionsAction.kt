package fr.tmenier.api.auth.actions

import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@ApplicationScoped
class RevokeAllSessionsAction(
    private val jwt: JsonWebToken,
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    @Transactional
    fun execute(): Long = refreshTokenRepository.revokeAllForUser(UUID.fromString(jwt.name))
}
