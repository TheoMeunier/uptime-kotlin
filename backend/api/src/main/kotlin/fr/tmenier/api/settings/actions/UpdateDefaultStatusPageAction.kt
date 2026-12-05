package fr.tmenier.api.settings.actions

import fr.tmenier.api.settings.dtos.DefaultStatusPageSettingsDto
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

@ApplicationScoped
class UpdateDefaultStatusPageAction(
    private val instanceSettingsRepository: InstanceSettingsRepository,
) {
    @Transactional
    fun execute(isPrivate: Boolean): DefaultStatusPageSettingsDto {
        val settings = instanceSettingsRepository.updateDefaultStatusPagePrivate(isPrivate)
        logger.info { "Default status page set to ${if (settings.defaultStatusPagePrivate) "private" else "public"}" }

        return DefaultStatusPageSettingsDto(settings.defaultStatusPagePrivate)
    }
}
