package fr.tmenier.api.auth.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class TwoFactorSetupResponse(
    val secret: String,
    val otpauthUri: String,
)
