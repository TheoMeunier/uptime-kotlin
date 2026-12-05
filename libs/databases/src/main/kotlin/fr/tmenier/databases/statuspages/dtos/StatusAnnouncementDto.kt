package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.AnnouncementSeverity
import fr.tmenier.databases.statuspages.model.AnnouncementState
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.util.UUID

@RegisterForReflection
data class StatusAnnouncementDto(
    val id: UUID,
    val title: String,
    val body: String?,
    val severity: AnnouncementSeverity,
    val state: AnnouncementState,
    val startsAt: Instant,
    val endsAt: Instant?,
    val showOnGlobal: Boolean,
    val pages: List<AnnouncementPageRefDto>,
    val createdAt: Instant,
    val updatedAt: Instant,
)
