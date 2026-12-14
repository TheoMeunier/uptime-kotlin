package fr.tmenier.api.auth.services

import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import jakarta.enterprise.context.ApplicationScoped
import java.time.Clock
import java.time.Duration
import java.util.UUID

@ApplicationScoped
class PasswordConfirmationService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val clock: Clock,
) {
    fun isRecent(
        userId: UUID,
        sessionId: UUID?,
    ): Boolean {
        if (sessionId == null) return false

        val confirmedAt = refreshTokenRepository.passwordConfirmedAt(sessionId, userId) ?: return false
        return !confirmedAt.plus(VALIDITY).isBefore(clock.instant())
    }

    fun confirm(
        userId: UUID,
        sessionId: UUID,
    ): Boolean = refreshTokenRepository.confirmPassword(sessionId, userId, clock.instant())

    companion object {
        val VALIDITY: Duration = Duration.ofMinutes(15)
    }
}
