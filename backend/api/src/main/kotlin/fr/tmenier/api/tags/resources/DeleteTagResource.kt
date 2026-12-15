package fr.tmenier.api.tags.resources

import fr.tmenier.api.tags.actions.DeleteTagAction
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.util.UUID

@Path("/api/tags/{tagId}/remove")
@Produces(MediaType.APPLICATION_JSON)
class DeleteTagResource(
    private val deleteTagAction: DeleteTagAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun delete(
        @PathParam("tagId") tagId: UUID,
    ): Response {
        deleteTagAction.execute(tagId)

        return Response.noContent().build()
    }
}
