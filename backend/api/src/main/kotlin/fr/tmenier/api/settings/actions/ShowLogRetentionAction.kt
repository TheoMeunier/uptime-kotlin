package fr.tmenier.api.settings.actions

import fr.tmenier.databases.settings.dtos.LogRetentionSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ShowLogRetentionAction(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    fun execute(): LogRetentionSettingsDto = LogRetentionSettingsDto(instanceSettingsRepository.defaultLogRetentionDays())
}
