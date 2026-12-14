package fr.tmenier.databases.auth.entities

import fr.tmenier.databases.users.entities.UserEntity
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
@Table(name = "refresh_token")
class RefreshTokenEntity : PanacheEntityBase {
    @Id
    @Column(nullable = false, length = 100)
    lateinit var id: UUID

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    lateinit var user: UserEntity

    @Column(name = "refresh_token_hash", nullable = false, length = 64)
    lateinit var refreshTokenHash: String

    @Column(name = "expired_at", nullable = false)
    lateinit var expiredAt: Instant

    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant

    @Column(name = "last_used_at")
    var lastUsedAt: Instant? = null

    @Column(name = "user_agent", length = 512)
    var userAgent: String? = null

    @Column(name = "ip_address", length = 45)
    var ipAddress: String? = null

    @Column(name = "password_confirmed_at")
    var passwordConfirmedAt: Instant? = null
}
