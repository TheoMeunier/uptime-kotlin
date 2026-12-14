package fr.tmenier.api.backup.actions

import fr.tmenier.api.backup.dtos.BackupDocument
import fr.tmenier.api.backup.model.SecretsMode
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.jboss.logging.Logger
import java.util.UUID

@ApplicationScoped
class CreatePlainBackupAction(
    private val userRepository: UserRepository,
    private val createBackupAction: CreateBackupAction,
) {
    private val log = Logger.getLogger(CreatePlainBackupAction::class.java)

    @Transactional
    fun execute(
        userId: UUID,
        ipAddress: String?,
    ): BackupDocument {
        val user = userRepository.findById(userId)

        log.warnf("Plain-text backup downloaded by user %s (%s) from %s", user.id, user.email, ipAddress ?: "unknown")
        return createBackupAction.execute(SecretsMode.PLAIN)
    }
}
