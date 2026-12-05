package fr.tmenier.api.setup.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class DemoCredentials(
    val email: String,
    val password: String,
)
