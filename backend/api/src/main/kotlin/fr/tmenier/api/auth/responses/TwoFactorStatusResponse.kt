package fr.tmenier.api.auth.responses

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class TwoFactorStatusResponse(
    val enabled: Boolean,
    val enabledAt: Instant?,
    val recoveryCodesRemaining: Long,
)
