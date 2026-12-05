package fr.tmenier.databases.settings.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class LogRetentionPreviewDto(
    val retentionDays: Int?,
    val logsToDelete: Long,
    val totalLogs: Long,
    val oldestLogAt: java.time.Instant?,
)
