package fr.tmenier.api.setup.actions

import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ShowApplicationStatusAction(
    private val userRepository: UserRepository,
) {
    fun execute(): Boolean {
        val totalUser = userRepository.countAll()

        return totalUser.toInt() > 0
    }
}
