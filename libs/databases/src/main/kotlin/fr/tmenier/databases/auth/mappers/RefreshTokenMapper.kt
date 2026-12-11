package fr.tmenier.databases.auth.mappers

import fr.tmenier.databases.auth.dtos.RefreshTokenDto
import fr.tmenier.databases.auth.entities.RefreshTokenEntity
import fr.tmenier.databases.users.mappers.UserMapper

object RefreshTokenMapper {
    fun fromEntity(refreshTokenEntity: RefreshTokenEntity): RefreshTokenDto =
        RefreshTokenDto(
            id = refreshTokenEntity.id,
            tokenHash = refreshTokenEntity.refreshTokenHash,
            expiredAt = refreshTokenEntity.expiredAt,
            user = refreshTokenEntity.user.let { UserMapper.fromEntity(it) },
            createdAt = refreshTokenEntity.createdAt,
            lastUsedAt = refreshTokenEntity.lastUsedAt,
            userAgent = refreshTokenEntity.userAgent,
            ipAddress = refreshTokenEntity.ipAddress,
        )

    fun toEntity(refreshTokenDto: RefreshTokenDto): RefreshTokenEntity =
        RefreshTokenEntity().apply {
            id = refreshTokenDto.id
            refreshTokenHash = refreshTokenDto.tokenHash
            expiredAt = refreshTokenDto.expiredAt
            user = refreshTokenDto.user.let { UserMapper.toEntity(it) }
            createdAt = refreshTokenDto.createdAt
            lastUsedAt = refreshTokenDto.lastUsedAt
            userAgent = refreshTokenDto.userAgent
            ipAddress = refreshTokenDto.ipAddress
        }
}
