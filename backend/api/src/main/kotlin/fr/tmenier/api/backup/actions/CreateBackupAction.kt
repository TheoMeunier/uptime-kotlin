package fr.tmenier.api.backup.actions

import fr.tmenier.api.backup.dtos.BackupDocument
import fr.tmenier.api.backup.sections.BackupSections
import fr.tmenier.api.backup.services.BackupSecretsService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.eclipse.microprofile.config.inject.ConfigProperty
import tmenier.fr.common.enums.backup.SecretsMode
import java.time.Instant

@ApplicationScoped
class CreateBackupAction(
    private val sections: BackupSections,
    private val secretsService: BackupSecretsService,
    @ConfigProperty(name = "uptime.version", defaultValue = "dev")
    private val version: String,
) {
    @Transactional
    fun execute(
        secrets: SecretsMode,
        now: Instant = Instant.now(),
    ): BackupDocument {
        val items =
            sections.all.associate { section ->
                section.kind to section.backup().onEach { if (secrets == SecretsMode.PLAIN) secretsService.reveal(it) }
            }
        return BackupDocument.of(version = version, createdAt = now, secrets = secrets, items = items)
    }
}
