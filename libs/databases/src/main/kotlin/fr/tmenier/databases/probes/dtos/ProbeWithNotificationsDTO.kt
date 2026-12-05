package fr.tmenier.databases.probes.dtos

import fr.tmenier.databases.notifications.dtos.NotificationDto
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class ProbeWithNotificationsDTO(
    val probe: ProbeDTO,
    val notifications: List<NotificationDto>,
)
