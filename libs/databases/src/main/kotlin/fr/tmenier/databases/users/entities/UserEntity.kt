package fr.tmenier.databases.users.entities

import fr.tmenier.databases.auth.entities.RefreshTokenEntity
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.hibernate.orm.panache.kotlin.PanacheEntityBase
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserEntity : PanacheEntityBase {
    @Id
    @Column(nullable = false, length = 100)
    lateinit var id: UUID

    @Column(nullable = false, length = 255)
    lateinit var name: String

    @Column(nullable = false, unique = true, length = 255)
    lateinit var email: String

    @Column(nullable = false)
    lateinit var password: String

    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false)
    var role: UserRole = UserRole.ADMIN

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    lateinit var createdAt: Instant

    @Column(name = "must_change_password", nullable = false)
    var mustChangePassword: Boolean = false

    @Column(name = "onboarding_completed_at")
    var onboardingCompletedAt: Instant? = null

    @Column(name = "totp_secret")
    var totpSecret: String? = null

    @Column(name = "totp_enabled_at")
    var totpEnabledAt: Instant? = null

    @Column(name = "totp_last_step")
    var totpLastStep: Long? = null

    @OneToMany(mappedBy = "user", cascade = [CascadeType.REMOVE])
    var refreshToken: MutableList<RefreshTokenEntity> = mutableListOf()
}
