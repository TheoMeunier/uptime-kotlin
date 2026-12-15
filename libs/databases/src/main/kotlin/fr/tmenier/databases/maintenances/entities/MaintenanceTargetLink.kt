package fr.tmenier.databases.maintenances.entities

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.UUID

@Embeddable
data class MaintenanceTargetLink(
    @Column(name = "maintenance_window_id", nullable = false)
    var windowId: UUID? = null,
    @Column(name = "probe_id", nullable = false)
    var probeId: UUID? = null,
) : Serializable
