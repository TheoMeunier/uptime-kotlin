package fr.tmenier.api.auth.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class OnboardingResponse(
    val completed: Boolean,
)
