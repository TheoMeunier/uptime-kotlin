package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.actions.PublicStatusFeedAction
import fr.tmenier.api.statuspages.services.PublicJsonResponder
import fr.tmenier.api.statuspages.services.StatusPageAccessGuard
import jakarta.annotation.security.PermitAll
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Request
import jakarta.ws.rs.core.Response

@Path("/api/status/{slug}/feed")
@Produces(MediaType.APPLICATION_JSON)
class PublicStatusFeedResource(
    private val publicStatusFeedAction: PublicStatusFeedAction,
    private val responder: PublicJsonResponder,
    private val accessGuard: StatusPageAccessGuard,
) {
    @GET
    @PermitAll
    fun feed(
        @PathParam("slug") slug: String,
        @Context request: Request,
    ): Response {
        val cachePolicy = accessGuard.ensureReadable(slug)
        return responder.respond(request, publicStatusFeedAction.forPage(slug), cachePolicy)
    }
}
