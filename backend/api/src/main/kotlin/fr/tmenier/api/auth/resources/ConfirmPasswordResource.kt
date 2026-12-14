package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.ConfirmPasswordAction
import fr.tmenier.api.auth.extensions.sessionId
import fr.tmenier.api.auth.extensions.userId
import fr.tmenier.api.auth.requests.ConfirmPasswordRequest
import fr.tmenier.databases.users.model.UserRole
import io.vertx.core.http.HttpServerRequest
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken

@Path("/api/auth/confirm-password")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ConfirmPasswordResource(
    private val confirmPasswordAction: ConfirmPasswordAction,
    private val jwt: JsonWebToken,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun confirm(
        @Valid payload: ConfirmPasswordRequest,
        @Context request: HttpServerRequest,
    ): Response {
        confirmPasswordAction.execute(jwt.userId(), jwt.sessionId(), payload, request.remoteAddress()?.host())
        return Response.noContent().build()
    }
}
