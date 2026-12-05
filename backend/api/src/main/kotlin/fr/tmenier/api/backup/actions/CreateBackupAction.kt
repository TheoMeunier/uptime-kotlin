package fr.tmenier.api.backup.actions

import fr.tmenier.api.backup.dtos.BackupDocument
import fr.tmenier.api.backup.model.SecretsMode
import fr.tmenier.api.backup.sections.BackupSections
import fr.tmenier.api.backup.services.BackupSecretsService
import fr.tmenier.platform.config.UptimeConfig
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant

@ApplicationScoped
class CreateBackupAction(
    private val sections: BackupSections,
    private val secretsService: BackupSecretsService,
    config: UptimeConfig,
) {
    private val version: String = config.version()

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
