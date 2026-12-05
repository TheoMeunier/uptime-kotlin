package fr.tmenier.api.backup.exceptions

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response
import tmenier.fr.common.enums.backup.BackupItemKind

class RestoreAbortedException(
    kind: BackupItemKind,
    name: String,
    cause: Throwable,
) : ApiException(
        ERROR_CODE,
        "Restore stopped on ${kind.name.lowercase()} \"$name\": ${cause.message ?: cause.javaClass.simpleName}. Nothing was restored.",
        Response.Status.BAD_REQUEST,
    ) {
    companion object {
        const val ERROR_CODE = "RESTORE_ABORTED"
    }
}
