package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.responses.TwoFactorStatusResponse
import fr.tmenier.databases.auth.repositories.RecoveryCodeRepository
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ShowTwoFactorAction(
    private val userRepository: UserRepository,
    private val recoveryCodeRepository: RecoveryCodeRepository,
) {
    fun execute(userId: UUID): TwoFactorStatusResponse {
        val enabledAt = userRepository.findById(userId).totpEnabledAt

        return TwoFactorStatusResponse(
            enabled = enabledAt != null,
            enabledAt = enabledAt,
            recoveryCodesRemaining = if (enabledAt != null) recoveryCodeRepository.countRemaining(userId) else 0,
        )
    }
}
