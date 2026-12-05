package fr.tmenier.api.settings.actions

import fr.tmenier.api.settings.dtos.DefaultStatusPageSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ShowDefaultStatusPageAction(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    fun execute(): DefaultStatusPageSettingsDto = DefaultStatusPageSettingsDto(instanceSettingsRepository.isDefaultStatusPagePrivate())
}
