package fr.tmenier.databases.probes.entities

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "probes_monitors_logs")
class ProbeMonitorLogEntity : PanacheEntityBase {
    @Id
    @Column(nullable = false)
    lateinit var id: UUID

    @Column(nullable = false)
    lateinit var status: ProbeMonitorLogStatus

    @Column(name = "response_time", nullable = false)
    var responseTime: Long = 0L

    @Column(name = "message", nullable = false)
    lateinit var message: String

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "probe_id", nullable = false)
    lateinit var probe: ProbeEntity

    @Column(name = "run_at", nullable = false, updatable = false)
    lateinit var runAt: Instant

    @Column(name = "probe_check_job_id", updatable = false)
    var checkTaskId: UUID? = null

    @Column(name = "under_maintenance", nullable = false, updatable = false)
    var underMaintenance: Boolean = false
}
