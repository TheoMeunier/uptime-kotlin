package fr.tmenier.api.auth.actions

import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock
import java.util.UUID

@ApplicationScoped
class CompleteOnboardingAction(
    private val userRepository: UserRepository,
    private val clock: Clock,
) {
    @Transactional
    fun execute(userId: UUID) {
        userRepository.markOnboardingCompleted(userId, clock.instant())
    }
}
