package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.ShowProbeForEditAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/edit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class EditProbeResource(
    private val showProbeForEditAction: ShowProbeForEditAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun edit(
        @PathParam("probeId") probeId: UUID,
    ): Response = Response.ok(showProbeForEditAction.execute(probeId)).build()
}
