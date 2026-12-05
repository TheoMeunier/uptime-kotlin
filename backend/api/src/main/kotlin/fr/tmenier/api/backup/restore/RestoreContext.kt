package fr.tmenier.api.backup.restore

import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.backup.model.BackupItemKind
import java.time.Instant

class RestoreContext(
    val now: Instant,
    private val plan: RestorePlan,
) {
    fun accepted(kind: BackupItemKind): List<ObjectNode> = plan.accepted(kind)
}
