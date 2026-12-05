package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.ListSessionsAction
import fr.tmenier.api.auth.extensions.sessionId
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.web.toUuidOrNull
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken
import tmenier.fr.common.config.DemoMode

@Path("/api/auth/sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ListSessionsResource(
    private val listSessionsAction: ListSessionsAction,
    private val demoMode: DemoMode,
    private val jwt: JsonWebToken,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun sessions(
        @QueryParam("current") current: String?,
    ): Response {
        val sessions = listSessionsAction.execute(jwt.sessionId() ?: current.toUuidOrNull())

        return Response.ok(if (demoMode.enabled) sessions.filter { it.current } else sessions).build()
    }
}
