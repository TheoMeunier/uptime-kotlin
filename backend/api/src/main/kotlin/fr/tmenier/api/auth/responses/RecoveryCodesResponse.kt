package fr.tmenier.api.auth.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class RecoveryCodesResponse(
    val recoveryCodes: List<String>,
)
