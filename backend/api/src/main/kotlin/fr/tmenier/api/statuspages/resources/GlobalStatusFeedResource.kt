package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.probes.services.StatusSnapshotService.Companion.CACHE_POLICY
import fr.tmenier.api.probes.services.StatusSnapshotService.Companion.PRIVATE_CACHE_POLICY
import fr.tmenier.api.statuspages.actions.PublicStatusFeedAction
import fr.tmenier.api.statuspages.services.PublicJsonResponder
import fr.tmenier.api.statuspages.services.StatusPageAccessGuard
import io.quarkus.security.identity.SecurityIdentity
import jakarta.annotation.security.PermitAll
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Request
import jakarta.ws.rs.core.Response

@Path("/api/status-feed")
@Produces(MediaType.APPLICATION_JSON)
class GlobalStatusFeedResource(
    private val publicStatusFeedAction: PublicStatusFeedAction,
    private val responder: PublicJsonResponder,
    private val accessGuard: StatusPageAccessGuard,
    private val identity: SecurityIdentity,
) {
    @GET
    @PermitAll
    fun feed(
        @Context request: Request,
    ): Response {
        accessGuard.ensureGlobalReadable()

        val cachePolicy = if (identity.isAnonymous) CACHE_POLICY else PRIVATE_CACHE_POLICY
        return responder.respond(request, publicStatusFeedAction.forGlobal(), cachePolicy)
    }
}
