package fr.tmenier.api.setup.resources

import fr.tmenier.api.setup.actions.CreateFirstUserAction
import fr.tmenier.api.setup.dtos.CreateFirstUserRequest
import jakarta.annotation.security.PermitAll
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/app/setup/first-user")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class CreateFirstUserResource(
    private val createFirstUserApplicationAction: CreateFirstUserAction,
) {
    @POST
    @PermitAll
    fun store(
        @Valid payload: CreateFirstUserRequest,
    ): Response {
        val result = createFirstUserApplicationAction.execute(payload)
        return Response.ok(result).build()
    }
}
