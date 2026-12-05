package fr.tmenier.api.backup.resources

import fr.tmenier.api.backup.actions.RestoreBackupAction
import fr.tmenier.api.backup.dtos.BackupDocument
import fr.tmenier.api.backup.dtos.RestoreReport
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.web.BadRequestException
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DefaultValue
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import tmenier.fr.common.enums.backup.ConflictStrategy

@Path("/api/backup/restore")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class RestoreBackupResource(
    private val restoreBackupAction: RestoreBackupAction,
) {
    @POST
    @RolesAllowed(UserRole.ADMIN_ROLE)
    fun restore(
        @QueryParam("dry_run") @DefaultValue("true") dryRun: Boolean,
        @QueryParam("on_conflict") @DefaultValue("skip") onConflict: String,
        document: BackupDocument?,
    ): RestoreReport =
        restoreBackupAction.execute(
            document = document ?: throw BadRequestException("The backup file is empty"),
            strategy = ConflictStrategy.fromQuery(onConflict),
            dryRun = dryRun,
        )
}
