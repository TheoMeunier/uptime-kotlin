package fr.tmenier.databases.maintenances.entities

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import org.hibernate.annotations.Synchronize

@Entity
@Immutable
@Table(name = "maintenance_window_targets")
@Synchronize("maintenance_window_probes", "maintenance_window_tags", "probe_tags")
class MaintenanceTargetEntity {
    @EmbeddedId
    lateinit var link: MaintenanceTargetLink
}
