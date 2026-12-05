package fr.tmenier.api.users

import fr.tmenier.api.auth.services.JwtService
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class UserFixtures(
    private val userRepository: UserRepository,
    private val jwtService: JwtService,
    private val bcryptService: BcryptService,
) {
    @Transactional
    fun user(
        role: UserRole = UserRole.ADMIN,
        password: String? = null,
    ): UserDto {
        val suffix = UUID.randomUUID().toString().take(8)
        val user =
            UserDto(
                id = UUID.randomUUID(),
                name = "User $suffix",
                email = "user-$suffix@example.com",
                password = password?.let(bcryptService::hashPassword) ?: "not-a-hash",
                role = role,
            )

        userRepository.store(user)

        return user
    }

    fun token(user: UserDto): String = jwtService.generateJwt(user.id, user.name, user.email, user.role)

    fun token(role: UserRole = UserRole.ADMIN): String = token(user(role))

    @Transactional
    fun delete(id: UUID) {
        userRepository.delete(id)
    }
}
