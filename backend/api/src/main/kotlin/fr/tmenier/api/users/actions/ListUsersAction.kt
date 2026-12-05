package fr.tmenier.api.users.actions

import fr.tmenier.databases.users.dtos.UserListItemDto
import fr.tmenier.databases.users.mappers.UserMapper
import fr.tmenier.databases.users.repositories.UserRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ListUsersAction(
    private val userRepository: UserRepository,
) {
    fun execute(currentUserId: UUID): List<UserListItemDto> = userRepository.findAllOrdered().map { UserMapper.toListItemDto(it, currentUserId) }
}
