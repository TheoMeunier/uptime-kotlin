package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.LogoutAction
import fr.tmenier.api.auth.requests.RefreshTokenRequest
import jakarta.annotation.security.PermitAll
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/auth/logout")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class LogoutResource(
    private val logoutAction: LogoutAction,
) {
    @POST
    @PermitAll
    fun logout(
        @Valid payload: RefreshTokenRequest,
    ): Response {
        logoutAction.execute(payload)
        return Response.noContent().build()
    }
}
