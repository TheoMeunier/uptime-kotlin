package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.RevokeAllSessionsAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/auth/sessions/revoke-all")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class RevokeAllSessionsResource(
    private val revokeAllSessionsAction: RevokeAllSessionsAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    @Transactional
    fun revokeAll(): Response {
        val revoked = revokeAllSessionsAction.execute()

        return Response.ok(mapOf("revoked" to revoked)).build()
    }
}
