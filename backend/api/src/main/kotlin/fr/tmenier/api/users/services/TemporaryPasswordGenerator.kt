package fr.tmenier.api.users.services

import fr.tmenier.platform.crypto.SecureRandomService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class TemporaryPasswordGenerator(
    private val randomService: SecureRandomService,
) {
    fun generate(): String = randomService.groupedString(ALPHABET, GROUPS, GROUP_SIZE)

    companion object {
        const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789"
        const val GROUPS = 4
        const val GROUP_SIZE = 4
    }
}
