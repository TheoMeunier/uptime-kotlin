package fr.tmenier.api.users.resources

import fr.tmenier.api.users.actions.CreateUserAction
import fr.tmenier.api.users.requests.CreateUserRequest
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/users/new")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class CreateUserResource(
    private val createUserAction: CreateUserAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun create(
        @Valid payload: CreateUserRequest,
    ): Response = Response.ok(mapOf("id" to createUserAction.execute(payload))).build()
}
