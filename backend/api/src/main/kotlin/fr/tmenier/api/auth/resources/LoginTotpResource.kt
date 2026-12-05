package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.LoginTotpAction
import fr.tmenier.api.auth.requests.LoginTotpRequest
import fr.tmenier.platform.web.ApiException
import jakarta.annotation.security.PermitAll
import jakarta.transaction.Transactional
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/auth/login/totp")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class LoginTotpResource(
    private val loginTotpAction: LoginTotpAction,
) {
    @POST
    @PermitAll
    @Transactional(dontRollbackOn = [ApiException::class])
    fun login(
        @Valid payload: LoginTotpRequest,
    ): Response = Response.ok(loginTotpAction.execute(payload)).build()
}
