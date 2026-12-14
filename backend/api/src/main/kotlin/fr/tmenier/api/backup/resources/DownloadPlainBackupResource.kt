package fr.tmenier.api.backup.resources

import fr.tmenier.api.auth.extensions.userId
import fr.tmenier.api.auth.security.RequiresRecentPassword
import fr.tmenier.api.backup.actions.CreatePlainBackupAction
import fr.tmenier.databases.users.model.UserRole
import io.vertx.core.http.HttpServerRequest
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.eclipse.microprofile.jwt.JsonWebToken

@Path("/api/backup/plain")
class DownloadPlainBackupResource(
    private val createPlainBackupAction: CreatePlainBackupAction,
    private val jwt: JsonWebToken,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @RequiresRecentPassword
    @Produces(MediaType.APPLICATION_JSON)
    fun download(
        @Context request: HttpServerRequest,
    ): Response {
        val ipAddress = request.remoteAddress()?.host()

        return createPlainBackupAction.execute(jwt.userId(), ipAddress).asAttachment()
    }
}
