package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.probes.services.StatusSnapshotService
import fr.tmenier.api.statuspages.actions.ListStatusPageAction
import fr.tmenier.api.statuspages.services.PublicStatusPageCache
import fr.tmenier.api.statuspages.services.StatusPageAccessGuard
import jakarta.annotation.security.PermitAll
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.EntityTag
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Request
import jakarta.ws.rs.core.Response
import java.time.Instant

@Path("/api/status/{slug}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class PublicStatusPageResource(
    private val statusSnapshotService: StatusSnapshotService,
    private val listStatusPageAction: ListStatusPageAction,
    private val publicStatusPageCache: PublicStatusPageCache,
    private val accessGuard: StatusPageAccessGuard,
) {
    @GET
    @PermitAll
    fun show(
        @PathParam("slug") slug: String,
        @Context request: Request,
    ): Response {
        val cachePolicy = accessGuard.ensureReadable(slug)
        val now = Instant.now()
        val tag = EntityTag(statusSnapshotService.fingerprint(now, slug, listStatusPageAction.version(slug)), true)

        request.evaluatePreconditions(tag)?.let { notModified ->
            return notModified
                .tag(tag)
                .header(HttpHeaders.CACHE_CONTROL, cachePolicy)
                .header(HttpHeaders.VARY, HttpHeaders.AUTHORIZATION)
                .build()
        }

        return Response
            .ok(
                publicStatusPageCache.getOrCompute(slug, tag.value, now) {
                    listStatusPageAction.arrange(slug) { probeIds -> statusSnapshotService.snapshot(now, probeIds) }
                },
            ).tag(tag)
            .header(HttpHeaders.CACHE_CONTROL, cachePolicy)
            .header(HttpHeaders.VARY, HttpHeaders.AUTHORIZATION)
            .build()
    }
}
