package fr.tmenier.api.backup.actions

import fr.tmenier.api.backup.dtos.BackupDocument
import fr.tmenier.api.backup.dtos.RestoreReport
import fr.tmenier.api.backup.exceptions.UnsupportedBackupFormatException
import fr.tmenier.api.backup.restore.RestoreStep
import fr.tmenier.api.backup.services.RestoreExecutor
import fr.tmenier.api.backup.services.RestorePlanner
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import tmenier.fr.common.enums.backup.ConflictStrategy
import java.time.Instant

@ApplicationScoped
class RestoreBackupAction(
    private val planner: RestorePlanner,
    private val executor: RestoreExecutor,
) {
    @Transactional
    fun execute(
        document: BackupDocument,
        strategy: ConflictStrategy,
        dryRun: Boolean,
        now: Instant = Instant.now(),
    ): RestoreReport {
        checkFormat(document)

        val plan = planner.plan(document, strategy, now)
        if (!dryRun) executor.execute(plan)

        return RestoreReport(dryRun = dryRun, items = plan.steps.map(RestoreStep::toReport))
    }

    private fun checkFormat(document: BackupDocument) {
        val format = document.format ?: throw UnsupportedBackupFormatException("This is not an Uptime Kotlin backup")
        if (format > BackupDocument.FORMAT) {
            throw UnsupportedBackupFormatException(
                "This file was written by a newer version of Uptime Kotlin (format $format): update this instance first",
            )
        }
    }
}
