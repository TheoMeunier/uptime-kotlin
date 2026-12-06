package fr.tmenier.databases.statuspages.dtos

import fr.tmenier.databases.statuspages.model.StatusPageLayout
import fr.tmenier.databases.statuspages.model.StatusPageUptimePeriod
import java.util.UUID

data class SaveStatusPageDto(
    val id: UUID,
    val slug: String,
    val title: String,
    val description: String?,
    val defaultLayout: StatusPageLayout,
    val uptimePeriod: StatusPageUptimePeriod,
    val isPrivate: Boolean,
    val groups: List<SaveStatusPageGroupDto>,
    val customDomain: String? = null,
)
