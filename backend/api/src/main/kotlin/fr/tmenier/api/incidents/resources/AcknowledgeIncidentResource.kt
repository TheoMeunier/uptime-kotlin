package fr.tmenier.api.incidents.resources

import fr.tmenier.api.incidents.actions.AcknowledgeIncidentAction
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

@Path("/api/incidents/{incidentId}/acknowledge")
@Produces(MediaType.APPLICATION_JSON)
class AcknowledgeIncidentResource(
    private val acknowledgeIncidentAction: AcknowledgeIncidentAction,
    private val jwt: JsonWebToken,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun acknowledge(
        @PathParam("incidentId") incidentId: UUID,
    ): Response = Response.ok(acknowledgeIncidentAction.execute(incidentId, UUID.fromString(jwt.name))).build()
}
