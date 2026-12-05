package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.SaveStatusPageAction
import fr.tmenier.api.statuspages.domains.RequestHost
import fr.tmenier.api.statuspages.requests.SaveStatusPageRequest
import fr.tmenier.databases.users.model.UserRole
import io.vertx.core.http.HttpServerRequest
import jakarta.annotation.security.RolesAllowed
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/status-pages/new")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class CreateStatusPageResource(
    private val saveStatusPageAction: SaveStatusPageAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun create(
        @Valid payload: SaveStatusPageRequest,
        @Context request: HttpServerRequest,
    ): Response {
        val id = saveStatusPageAction.execute(payload, currentHost = RequestHost.of(request))
        return Response.ok(mapOf("id" to id)).build()
    }
}
