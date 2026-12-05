package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.DeleteProbeAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteProbeResource(
    private val deleteProbeAction: DeleteProbeAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun removeProbe(
        @PathParam("probeId") probeId: UUID,
    ): Response {
        deleteProbeAction.execute(probeId)

        return Response.noContent().build()
    }
}
