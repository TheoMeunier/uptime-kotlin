package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.StatusPageLayout
import fr.tmenier.databases.statuspages.model.StatusPageUptimePeriod
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class StatusPageListItemDto(
    val id: UUID,
    val slug: String,
    val title: String,
    val description: String?,
    val defaultLayout: StatusPageLayout,
    val uptimePeriod: StatusPageUptimePeriod,
    val isPrivate: Boolean,
    val groupCount: Int,
    val probeCount: Int,
    val updatedAt: Instant,
    val customDomain: String? = null,
)
