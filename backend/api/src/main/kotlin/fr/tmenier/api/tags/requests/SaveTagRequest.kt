package fr.tmenier.api.tags.requests

import fr.tmenier.databases.tags.model.TagColor
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@RegisterForReflection
class SaveTagRequest {
    @field:NotBlank(message = "Name is required")
    @field:Size(max = 50, message = "Name must be at most 50 characters")
    lateinit var name: String

    var color: TagColor = TagColor.GRAY

    var probeIds: List<UUID>? = null
}
