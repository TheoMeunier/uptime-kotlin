package fr.tmenier.api.users.resources

import fr.tmenier.api.users.actions.DeleteUserAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@Path("/api/users/{userId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteUserResource(
    private val deleteUserAction: DeleteUserAction,
    private val jwt: JsonWebToken,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("userId") userId: UUID,
    ): Response {
        deleteUserAction.execute(UUID.fromString(jwt.name), userId)

        return Response.noContent().build()
    }
}
