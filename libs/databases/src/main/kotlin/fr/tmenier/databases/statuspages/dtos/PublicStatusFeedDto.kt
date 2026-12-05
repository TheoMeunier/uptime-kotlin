package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class PublicStatusFeedDto(
    val announcements: List<PublicAnnouncementDto>,
)
