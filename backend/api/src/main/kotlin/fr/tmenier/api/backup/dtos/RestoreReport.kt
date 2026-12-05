package fr.tmenier.api.backup.dtos

import fr.tmenier.api.backup.model.BackupItemKind
import fr.tmenier.api.backup.model.RestoreIssueCode
import fr.tmenier.api.backup.model.RestoreOutcome
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class RestoreReport(
    val dryRun: Boolean,
    val items: List<RestoreItemReport>,
)

@RegisterForReflection
data class RestoreItemReport(
    val kind: BackupItemKind,
    val ref: String?,
    val name: String,
    val outcome: RestoreOutcome,
    val newName: String?,
    val issues: List<RestoreIssue>,
)

@RegisterForReflection
data class RestoreIssue(
    val code: RestoreIssueCode,
    val detail: String? = null,
    val target: BackupItemKind? = null,
)
