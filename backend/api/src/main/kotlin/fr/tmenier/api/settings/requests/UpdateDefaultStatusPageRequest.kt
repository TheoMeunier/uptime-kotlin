package fr.tmenier.api.settings.requests

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
class UpdateDefaultStatusPageRequest {
    var isPrivate: Boolean = false
}
