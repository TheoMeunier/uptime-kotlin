package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.OnOffProbeAction
import fr.tmenier.api.probes.requests.OnOffRequest
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/update-on-off")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class OnOffProbeResource(
    private val onOffProbeAction: OnOffProbeAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun onOffProbeMonitor(
        @PathParam("probeId") probeId: UUID,
        @Valid payload: OnOffRequest,
    ): Response {
        onOffProbeAction.execute(probeId, payload.enabled)

        return Response.ok().build()
    }
}
