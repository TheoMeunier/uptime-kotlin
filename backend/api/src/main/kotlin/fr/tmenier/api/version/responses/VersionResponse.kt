package fr.tmenier.api.version.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class VersionResponse(
    val version: String,
)
