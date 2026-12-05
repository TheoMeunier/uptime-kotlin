package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.RegeneratePushTokenAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/push/regenerate")
@Produces(MediaType.APPLICATION_JSON)
class RegeneratePushTokenResource(
    private val regeneratePushTokenAction: RegeneratePushTokenAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun regenerate(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        val token = regeneratePushTokenAction.execute(probeId)

        return Response.ok(mapOf("token" to token)).build()
    }
}
