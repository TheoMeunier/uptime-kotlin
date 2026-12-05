package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.probes.model.PushSignal
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant

@RegisterForReflection
data class ProbePushDTO(
    val token: String?,
    val armedAt: Instant,
    val lastPushAt: Instant?,
    val lastPushSignal: PushSignal?,
    val lastPushMessage: String?,
    val pushCount: Long,
)
