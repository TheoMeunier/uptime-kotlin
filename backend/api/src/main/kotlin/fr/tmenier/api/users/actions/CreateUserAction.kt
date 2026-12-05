package fr.tmenier.api.users.actions

import fr.tmenier.api.users.requests.CreateUserRequest
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import fr.tmenier.platform.web.ApiException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.Locale
import java.util.UUID

@ApplicationScoped
class CreateUserAction(
    private val userRepository: UserRepository,
    private val bcryptService: BcryptService,
) {
    @Transactional
    fun execute(payload: CreateUserRequest): UUID {
        val email = payload.email.trim().lowercase(Locale.ROOT)

        if (userRepository.existsByEmail(email)) {
            throw ApiException(EMAIL_ALREADY_USED, "An account already uses this email address.", Response.Status.CONFLICT)
        }

        val id = UUID.randomUUID()

        userRepository.store(
            UserDto(
                id = id,
                name = payload.name.trim(),
                email = email,
                password = bcryptService.hashPassword(payload.password),
                role = payload.role,
            ),
        )

        return id
    }

    companion object {
        const val EMAIL_ALREADY_USED = "EMAIL_ALREADY_USED"
    }
}
