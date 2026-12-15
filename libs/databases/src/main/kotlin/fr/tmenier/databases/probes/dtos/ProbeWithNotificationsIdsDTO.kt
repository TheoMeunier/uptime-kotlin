package fr.tmenier.databases.probes.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class ProbeWithNotificationsIdsDTO(
    val probe: ProbeDTO,
    val notifications: List<UUID>,
    val tagIds: List<UUID> = emptyList(),
)
