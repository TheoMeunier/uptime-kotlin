package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.CheckProbeNowAction
import fr.tmenier.databases.probes.model.ImmediateCheckOutcome
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/check-now")
@Produces(MediaType.APPLICATION_JSON)
class CheckProbeNowResource(
    private val checkProbeNowAction: CheckProbeNowAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun checkNow(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        val outcome = checkProbeNowAction.execute(probeId)
        val body = mapOf("status" to outcome.name.lowercase())

        return when (outcome) {
            ImmediateCheckOutcome.TRIGGERED -> Response.ok(body)
            ImmediateCheckOutcome.ALREADY_RUNNING -> Response.accepted(body)
            ImmediateCheckOutcome.DISABLED -> Response.status(Response.Status.CONFLICT).entity(body)
        }.build()
    }
}
