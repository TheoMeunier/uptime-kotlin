package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.SaveProbeAction
import fr.tmenier.api.probes.requests.BaseSaveProbeRequest
import fr.tmenier.api.probes.requests.OnCreate
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.transaction.Transactional
import jakarta.validation.Valid
import jakarta.validation.groups.ConvertGroup
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/probes/new")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class CreateProbeResource(
    private val saveProbeAction: SaveProbeAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Transactional
    fun store(
        @Valid @ConvertGroup(to = OnCreate::class) payload: BaseSaveProbeRequest,
    ): Response {
        saveProbeAction.execute(payload)

        return Response.ok().build()
    }
}
