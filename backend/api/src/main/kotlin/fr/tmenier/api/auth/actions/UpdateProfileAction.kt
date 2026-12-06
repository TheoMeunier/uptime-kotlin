package fr.tmenier.api.auth.actions

import fr.tmenier.api.auth.requests.UpdateProfileRequest
import fr.tmenier.api.users.actions.CreateUserAction.Companion.EMAIL_ALREADY_USED
import fr.tmenier.databases.users.mappers.UserMapper
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.web.ApiException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@ApplicationScoped
class UpdateProfileAction(
    private val jwt: JsonWebToken,
    private val userRepository: UserRepository,
) {
    @Transactional
    fun execute(payload: UpdateProfileRequest) {
        val userId = UUID.fromString(jwt.name)
        val userDto = UserMapper.fromEntity(userRepository.findById(userId))

        if (userRepository.existsByEmail(payload.email.trim(), excludingId = userId)) {
            throw ApiException(EMAIL_ALREADY_USED, "An account already uses this email address.", Response.Status.CONFLICT)
        }

        val user =
            userDto.copy(
                name = payload.name,
                email = payload.email,
            )

        userRepository.update(user)
    }
}
