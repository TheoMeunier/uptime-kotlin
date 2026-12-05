package fr.tmenier.api.settings.actions

import fr.tmenier.databases.settings.dtos.LogRetentionSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

@ApplicationScoped
class UpdateLogRetentionAction(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    @Transactional
    fun execute(logRetentionDays: Int?): LogRetentionSettingsDto {
        val settings = instanceSettingsRepository.updateLogRetentionDays(logRetentionDays)
        logger.info { "Default probe log retention set to ${settings.logRetentionDays ?: "unlimited"} day(s)" }

        return LogRetentionSettingsDto(settings.logRetentionDays)
    }
}
