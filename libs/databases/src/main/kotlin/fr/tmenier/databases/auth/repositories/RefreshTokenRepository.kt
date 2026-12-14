package fr.tmenier.databases.auth.repositories

import fr.tmenier.databases.auth.dtos.RefreshTokenDto
import fr.tmenier.databases.auth.entities.RefreshTokenEntity
import fr.tmenier.databases.auth.mappers.RefreshTokenMapper
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.mappers.UserMapper
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import io.quarkus.panache.common.Sort
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class RefreshTokenRepository : PanacheRepositoryBase<RefreshTokenEntity, UUID> {
    fun findByTokenHash(tokenHash: String): RefreshTokenDto? {
        val rt = find("refreshTokenHash = ?1", tokenHash).firstResult() ?: return null

        return RefreshTokenMapper.fromEntity(rt)
    }

    fun findActiveByUser(userId: UUID): List<RefreshTokenDto> =
        find(
            "user.id = ?1 and expiredAt > ?2",
            Sort.by("createdAt", Sort.Direction.Descending),
            userId,
            Instant.now(),
        ).list().map(RefreshTokenMapper::fromEntity)

    fun storeRefreshToken(
        tokenHash: String,
        userDto: UserDto,
        now: Instant,
        userAgent: String? = null,
        ipAddress: String? = null,
    ): UUID {
        val id = UUID.randomUUID()

        RefreshTokenEntity()
            .apply {
                this.id = id
                this.user = UserMapper.toEntity(userDto)
                this.refreshTokenHash = tokenHash
                createdAt = now
                expiredAt = now.plus(REFRESH_TOKEN_LIFETIME_DAYS, ChronoUnit.DAYS)
                this.userAgent = userAgent?.take(USER_AGENT_MAX_LENGTH)
                this.ipAddress = ipAddress?.take(IP_ADDRESS_MAX_LENGTH)
            }.persist()

        return id
    }

    fun rotateRefreshToken(
        id: UUID,
        currentTokenHash: String,
        newTokenHash: String,
        now: Instant,
        userAgent: String? = null,
        ipAddress: String? = null,
    ): Boolean =
        update(
            "refreshTokenHash = ?1, lastUsedAt = ?2, expiredAt = ?3, userAgent = ?4, ipAddress = ?5 " +
                "where id = ?6 and refreshTokenHash = ?7",
            newTokenHash,
            now,
            now.plus(REFRESH_TOKEN_LIFETIME_DAYS, ChronoUnit.DAYS),
            userAgent?.take(USER_AGENT_MAX_LENGTH),
            ipAddress?.take(IP_ADDRESS_MAX_LENGTH),
            id,
            currentTokenHash,
        ) > 0

    fun confirmPassword(
        id: UUID,
        userId: UUID,
        now: Instant,
    ): Boolean = update("passwordConfirmedAt = ?1 where id = ?2 and user.id = ?3", now, id, userId) > 0

    fun passwordConfirmedAt(
        id: UUID,
        userId: UUID,
    ): Instant? = find("id = ?1 and user.id = ?2", id, userId).firstResult()?.passwordConfirmedAt

    fun revokeByTokenHash(tokenHash: String): Boolean = delete("refreshTokenHash = ?1", tokenHash) > 0

    fun revokeByIdForUser(
        id: UUID,
        userId: UUID,
    ): Boolean = delete("id = ?1 and user.id = ?2", id, userId) > 0

    fun revokeAllForUser(userId: UUID): Long = delete("user.id = ?1", userId)

    fun revokeAllForUserExcept(
        userId: UUID,
        keptSessionId: UUID?,
    ): Long =
        if (keptSessionId == null) {
            revokeAllForUser(userId)
        } else {
            delete("user.id = ?1 and id <> ?2", userId, keptSessionId)
        }

    fun revokeById(id: UUID): Boolean = delete("id = ?1", id) > 0

    fun purgeExpired(now: Instant = Instant.now()): Long = delete("expiredAt <= ?1", now)

    companion object {
        const val REFRESH_TOKEN_LIFETIME_DAYS = 3L
        private const val USER_AGENT_MAX_LENGTH = 512
        private const val IP_ADDRESS_MAX_LENGTH = 45
    }
}
