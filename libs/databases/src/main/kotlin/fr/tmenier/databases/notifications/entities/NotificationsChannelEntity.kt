package fr.tmenier.databases.notifications.entities

import com.fasterxml.jackson.databind.JsonNode
import fr.tmenier.databases.notifications.model.NotificationChannelsEnum
import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.UpdateTimestamp
import org.hibernate.type.SqlTypes
import tmenier.fr.databases.entities.ProbesEntity
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "notifications_channels")
class NotificationsChannelEntity : PanacheEntityBase {
    @Id
    @Column(nullable = false)
    lateinit var id: UUID

    @Column(nullable = false, length = 255)
    lateinit var name: String

    @Column(nullable = false)
    var type: NotificationChannelsEnum = NotificationChannelsEnum.DISCORD

    @Column(name = "is_default", nullable = false)
    var isDefault: Boolean = false

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    var content: JsonNode? = null

    @ManyToMany(mappedBy = "notifications", fetch = FetchType.LAZY)
    var probes: MutableSet<ProbesEntity> = mutableSetOf()

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    lateinit var updatedAt: Instant
}
