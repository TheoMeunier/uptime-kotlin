package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.EnableTwoFactorAction
import fr.tmenier.api.auth.extensions.sessionId
import fr.tmenier.api.auth.extensions.userId
import fr.tmenier.api.auth.requests.EnableTwoFactorRequest
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.web.noStore
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken

@Path("/api/profile/two-factor/enable")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class EnableTwoFactorResource(
    private val enableTwoFactorAction: EnableTwoFactorAction,
    private val jwt: JsonWebToken,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    @Transactional
    fun enable(
        @Valid payload: EnableTwoFactorRequest,
    ): Response = Response.ok(enableTwoFactorAction.execute(jwt.userId(), jwt.sessionId(), payload)).noStore().build()
}
