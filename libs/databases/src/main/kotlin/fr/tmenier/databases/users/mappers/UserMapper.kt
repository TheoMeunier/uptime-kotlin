package fr.tmenier.databases.users.mappers

import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.dtos.UserListItemDto
import fr.tmenier.databases.users.entities.UserEntity
import java.time.Instant
import java.util.UUID

object UserMapper {
    fun fromEntity(userEntity: UserEntity): UserDto =
        UserDto(
            id = userEntity.id,
            name = userEntity.name,
            email = userEntity.email,
            password = userEntity.password,
            createdAt = userEntity.createdAt,
            role = userEntity.role,
            mustChangePassword = userEntity.mustChangePassword,
            twoFactorEnabled = userEntity.totpEnabledAt != null,
        )

    fun toListItemDto(
        userEntity: UserEntity,
        currentUserId: UUID,
    ): UserListItemDto =
        UserListItemDto(
            id = userEntity.id,
            name = userEntity.name,
            email = userEntity.email,
            role = userEntity.role,
            createdAt = userEntity.createdAt,
            current = userEntity.id == currentUserId,
            mustChangePassword = userEntity.mustChangePassword,
            twoFactorEnabled = userEntity.totpEnabledAt != null,
        )

    fun toEntity(userDto: UserDto): UserEntity =
        UserEntity().apply {
            id = userDto.id
            name = userDto.name
            email = userDto.email
            password = userDto.password
            createdAt = userDto.createdAt ?: Instant.now()
            role = userDto.role
        }
}
