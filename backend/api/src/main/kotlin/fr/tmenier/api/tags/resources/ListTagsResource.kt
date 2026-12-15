package fr.tmenier.api.tags.resources

import fr.tmenier.api.tags.actions.ListTagsAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/tags")
@Produces(MediaType.APPLICATION_JSON)
class ListTagsResource(
    private val listTagsAction: ListTagsAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun list(): Response = Response.ok(listTagsAction.execute()).build()
}
