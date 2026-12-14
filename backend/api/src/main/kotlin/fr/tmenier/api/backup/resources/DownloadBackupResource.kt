package fr.tmenier.api.backup.resources

import fr.tmenier.api.backup.actions.CreateBackupAction
import fr.tmenier.api.backup.model.SecretsMode
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.web.BadRequestException
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.DefaultValue
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/backup")
class DownloadBackupResource(
    private val createBackupAction: CreateBackupAction,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE)
    @Produces(MediaType.APPLICATION_JSON)
    fun download(
        @QueryParam("secrets") @DefaultValue("encrypted") secrets: String,
    ): Response {
        if (SecretsMode.fromQuery(secrets) == SecretsMode.PLAIN) {
            throw BadRequestException("Plain-text backups require a password confirmation: use GET /api/backup/plain")
        }

        return createBackupAction.execute(SecretsMode.ENCRYPTED).asAttachment()
    }
}
