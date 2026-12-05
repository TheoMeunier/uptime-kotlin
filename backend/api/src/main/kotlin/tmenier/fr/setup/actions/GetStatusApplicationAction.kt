package tmenier.fr.setup.actions

import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class GetStatusApplicationAction(
    private val userRepository: UserRepository,
) {
    fun execute(): Boolean {
        val totalUser = userRepository.countAll()

        return totalUser.toInt() > 0
    }
}
