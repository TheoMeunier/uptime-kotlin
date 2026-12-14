package fr.tmenier.api.auth.exceptions

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class PasswordConfirmationRequiredException :
    ApiException(
        ERROR_CODE,
        "Confirm your password to continue.",
        Response.Status.FORBIDDEN,
    ) {
    companion object {
        const val ERROR_CODE = "PASSWORD_CONFIRMATION_REQUIRED"
    }
}
