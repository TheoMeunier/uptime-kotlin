package fr.tmenier.api.auth.resources

import fr.tmenier.api.auth.actions.CompleteOnboardingAction
import fr.tmenier.api.auth.responses.OnboardingResponse
import fr.tmenier.databases.users.model.UserRole
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

@Path("/api/profile/onboarding/complete")
@Produces(MediaType.APPLICATION_JSON)
class CompleteOnboardingResource(
    private val jwt: JsonWebToken,
    private val completeOnboardingAction: CompleteOnboardingAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun complete(): OnboardingResponse {
        completeOnboardingAction.execute(UUID.fromString(jwt.name))
        return OnboardingResponse(completed = true)
    }
}
