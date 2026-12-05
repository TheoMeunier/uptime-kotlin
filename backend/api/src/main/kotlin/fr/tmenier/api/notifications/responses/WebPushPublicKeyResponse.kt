package fr.tmenier.api.notifications.responses

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class WebPushPublicKeyResponse(
    val publicKey: String,
)
