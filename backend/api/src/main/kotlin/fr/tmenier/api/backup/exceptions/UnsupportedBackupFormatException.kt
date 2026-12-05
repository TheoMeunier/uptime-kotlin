package fr.tmenier.api.backup.exceptions

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class UnsupportedBackupFormatException(
    message: String,
) : ApiException(ERROR_CODE, message, Response.Status.BAD_REQUEST) {
    companion object {
        const val ERROR_CODE = "UNSUPPORTED_BACKUP_FORMAT"
    }
}
