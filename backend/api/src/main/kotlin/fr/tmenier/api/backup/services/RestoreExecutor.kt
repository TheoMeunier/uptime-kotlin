package fr.tmenier.api.backup.services

import fr.tmenier.api.backup.exceptions.RestoreAbortedException
import fr.tmenier.api.backup.restore.RestorePlan
import fr.tmenier.api.backup.sections.BackupSections
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class RestoreExecutor(
    private val sections: BackupSections,
    private val referenceRewriter: ReferenceRewriter,
) {
    fun execute(plan: RestorePlan) {
        plan.writableSteps().forEach { step ->
            val section = sections.of(step.kind)
            val request = referenceRewriter.rewrite(requireNotNull(step.item), section.references, plan::createdId).item
            val id =
                runCatching { section.create(request) }
                    .getOrElse { throw RestoreAbortedException(step.kind, step.finalKey.orEmpty(), it) }
            step.created(id)
        }
    }
}
