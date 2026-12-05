package fr.tmenier.databases.probes.entities

import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "worker_heartbeats")
class WorkerHeartbeatEntity : PanacheEntityBase {
    @Id
    @Column(name = "worker_id")
    lateinit var workerId: String

    @Column(name = "region", nullable = false)
    lateinit var region: String

    @Column(name = "last_seen_at", nullable = false)
    lateinit var lastSeenAt: Instant
}
