package fr.tmenier.databases.settings.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class LogRetentionSettingsDto(
    val logRetentionDays: Int?,
)
