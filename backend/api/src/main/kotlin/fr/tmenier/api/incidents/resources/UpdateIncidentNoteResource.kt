package fr.tmenier.api.incidents.resources

import fr.tmenier.api.incidents.actions.UpdateIncidentNoteAction
import fr.tmenier.api.incidents.requests.UpdateIncidentNoteRequest
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/incidents/{incidentId}/note")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class UpdateIncidentNoteResource(
    private val updateIncidentNoteAction: UpdateIncidentNoteAction,
) {
    @PUT
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun update(
        @PathParam("incidentId") incidentId: UUID,
        @Valid payload: UpdateIncidentNoteRequest,
    ): Response = Response.ok(updateIncidentNoteAction.execute(incidentId, payload)).build()
}
