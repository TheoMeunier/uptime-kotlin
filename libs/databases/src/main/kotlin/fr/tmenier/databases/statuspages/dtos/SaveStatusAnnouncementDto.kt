package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.AnnouncementSeverity
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class SaveStatusAnnouncementDto(
    val id: UUID,
    val title: String,
    val body: String?,
    val severity: AnnouncementSeverity,
    val startsAt: Instant,
    val endsAt: Instant?,
    val showOnGlobal: Boolean,
    val statusPageIds: Set<UUID>,
)
