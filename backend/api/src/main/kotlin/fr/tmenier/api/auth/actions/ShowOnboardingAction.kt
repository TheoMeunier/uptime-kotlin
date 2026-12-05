package fr.tmenier.api.auth.actions

import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ShowOnboardingAction(
    private val userRepository: UserRepository,
) {
    fun execute(userId: UUID): Boolean = userRepository.isOnboardingCompleted(userId)
}
