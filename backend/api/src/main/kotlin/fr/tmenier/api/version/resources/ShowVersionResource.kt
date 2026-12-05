package fr.tmenier.api.version.resources

import fr.tmenier.api.version.responses.VersionResponse
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.config.UptimeConfig
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/api/version")
@Produces(MediaType.APPLICATION_JSON)
class ShowVersionResource(
    config: UptimeConfig,
) {
    private val version: String = config.version()

    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE, UserRole.PASSWORD_CHANGE_REQUIRED_ROLE)
    fun show(): VersionResponse = VersionResponse(normalize(version))

    companion object {
        fun normalize(raw: String): String {
            val trimmed = raw.trim()
            return when {
                trimmed.isEmpty() -> "dev"
                trimmed.length > 1 && (trimmed[0] == 'v' || trimmed[0] == 'V') && trimmed[1].isDigit() -> trimmed.substring(1)
                else -> trimmed
            }
        }
    }
}
