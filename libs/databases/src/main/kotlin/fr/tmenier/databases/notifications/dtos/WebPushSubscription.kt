package fr.tmenier.databases.notifications.dtos

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class WebPushSubscription(
    val endpoint: String,
    val p256dh: String,
    val auth: String,
    val label: String? = null,
)
