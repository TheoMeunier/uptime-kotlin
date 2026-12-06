package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.AnnouncementSeverity
import java.time.Instant
import java.util.UUID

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
