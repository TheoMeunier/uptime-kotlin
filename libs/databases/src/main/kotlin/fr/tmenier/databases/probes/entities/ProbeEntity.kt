package fr.tmenier.databases.probes.entities

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.JsonNodeFactory
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.tags.entities.TagEntity
import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.UpdateTimestamp
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "probes")
class ProbeEntity : PanacheEntityBase {
    @Id
    @Column(nullable = false)
    lateinit var id: UUID

    @Column(nullable = false, length = 255)
    lateinit var name: String

    @Column(nullable = false)
    var interval: Int = 0

    @Column(nullable = false)
    var timeout: Int = 5

    @Column(name = "retry", nullable = false)
    var retry: Int = 0

    @Column(name = "interval_retry", nullable = false)
    var intervalRetry: Int = 0

    @Column(nullable = false)
    var enabled: Boolean = false

    @Column(nullable = false)
    var status: ProbeMonitorLogStatus = ProbeMonitorLogStatus.FAILURE

    @Column(name = "alerted_status", nullable = false)
    var alertedStatus: ProbeMonitorLogStatus = ProbeMonitorLogStatus.SUCCESS

    @Column(name = "alert_repeat_seconds", nullable = false)
    var alertRepeatSeconds: Int = 0

    @Column(name = "next_alert_at")
    var nextAlertAt: Instant? = null

    @Column(name = "alert_repeat_count", nullable = false)
    var alertRepeatCount: Int = 0

    @Column(name = "failing_since")
    var failingSince: Instant? = null

    @Column(name = "log_retention_days")
    var logRetentionDays: Int? = null

    @Column(nullable = false)
    var protocol: ProbeProtocol = ProbeProtocol.HTTP

    @Column(columnDefinition = "TEXT")
    var description: String? = null

    @Column(name = "last_run")
    var lastRun: Instant? = null

    @Column(name = "tls_expires_at")
    var tlsExpiresAt: Instant? = null

    @Column(name = "tls_checked_at")
    var tlsCheckedAt: Instant? = null

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var content: JsonNode? = null

    @Column(name = "regions_order", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var regionsOrder: JsonNode = JsonNodeFactory.instance.arrayNode()

    @Column(name = "next_check_at")
    var nextCheckAt: Instant? = null

    @ManyToMany(fetch = FetchType.LAZY, cascade = [CascadeType.REMOVE])
    @JoinTable(
        name = "probes_notifications_channels",
        joinColumns = [JoinColumn("probe_id")],
        inverseJoinColumns = [JoinColumn("notification_channel_id")],
    )
    var notifications: MutableSet<NotificationsChannelEntity> = mutableSetOf()

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "probe_tags",
        joinColumns = [JoinColumn("probe_id")],
        inverseJoinColumns = [JoinColumn("tag_id")],
    )
    var tags: MutableSet<TagEntity> = mutableSetOf()

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant

    @OneToMany(mappedBy = "probe", cascade = [CascadeType.REMOVE])
    var probesMonitorLogs: MutableList<ProbeMonitorLogEntity> = mutableListOf()
}
