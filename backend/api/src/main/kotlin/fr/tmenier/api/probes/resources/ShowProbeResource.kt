package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.ShowProbeAction
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.security.identity.SecurityIdentity
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/probes/{probeId}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ShowProbeResource(
    private val showProbeAction: ShowProbeAction,
    private val identity: SecurityIdentity,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun show(
        @PathParam("probeId") probeId: UUID,
        @QueryParam("hours") hours: Long,
    ): Response = Response.ok(showProbeAction.execute(probeId, hours, identity.hasRole(UserRole.ADMIN_ROLE))).build()
}
