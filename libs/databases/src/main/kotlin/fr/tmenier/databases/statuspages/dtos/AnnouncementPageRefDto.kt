package fr.tmenier.databases.statuspages.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class AnnouncementPageRefDto(
    val id: UUID,
    val slug: String,
    val title: String,
)
