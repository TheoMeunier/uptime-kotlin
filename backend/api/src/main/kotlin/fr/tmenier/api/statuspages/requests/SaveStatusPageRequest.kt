package fr.tmenier.api.statuspages.requests

import fr.tmenier.databases.statuspages.model.StatusPageLayout
import fr.tmenier.databases.statuspages.model.StatusPageUptimePeriod
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.util.UUID

@RegisterForReflection
class SaveStatusPageRequest {
    @field:NotBlank(message = "Slug is required")
    @field:Size(max = 64, message = "Slug must be at most 64 characters")
    @field:Pattern(
        regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
        message = "Slug must contain lower-case letters, digits and single dashes only",
    )
    lateinit var slug: String

    @field:NotBlank(message = "Title is required")
    @field:Size(max = 255, message = "Title must be at most 255 characters")
    lateinit var title: String

    var description: String? = null

    @field:NotNull(message = "Default layout is required")
    var defaultLayout: StatusPageLayout = StatusPageLayout.GRID

    @field:NotNull(message = "Uptime period is required")
    var uptimePeriod: StatusPageUptimePeriod = StatusPageUptimePeriod.H1

    var isPrivate: Boolean = false

    /** Optional host name serving the page at its root, e.g. `status.example.com`. */
    @field:Size(max = 253, message = "Custom domain must be at most 253 characters")
    var customDomain: String? = null

    @field:Valid
    @field:Size(max = 50, message = "A status page holds at most 50 groups")
    var groups: List<SaveStatusPageGroupRequest> = emptyList()
}

@RegisterForReflection
class SaveStatusPageGroupRequest {
    @field:Size(max = 255, message = "Group name must be at most 255 characters")
    var name: String? = null

    @field:Size(max = 200, message = "A group holds at most 200 probes")
    var probeIds: List<UUID> = emptyList()
}
