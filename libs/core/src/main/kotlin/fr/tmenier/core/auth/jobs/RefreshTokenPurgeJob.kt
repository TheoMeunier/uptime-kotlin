package fr.tmenier.core.auth.jobs

import fr.tmenier.databases.auth.repositories.RefreshTokenRepository
import fr.tmenier.platform.logging.logger
import io.quarkus.scheduler.Scheduled
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

@ApplicationScoped
class RefreshTokenPurgeJob(
    private val refreshTokenRepository: RefreshTokenRepository,
) {
    @Scheduled(cron = "0 15 3 * * ?", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    @Transactional
    fun purgeExpiredRefreshTokens() {
        try {
            val purged = refreshTokenRepository.purgeExpired()

            if (purged > 0) {
                logger.info { "Purged $purged expired refresh token(s)" }
            }
        } catch (error: Exception) {
            logger.error(error) { "Failed to purge expired refresh tokens" }
        }
    }
}
