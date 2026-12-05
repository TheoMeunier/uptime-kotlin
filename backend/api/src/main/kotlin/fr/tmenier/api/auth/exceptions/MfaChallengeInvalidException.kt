package fr.tmenier.api.auth.exceptions

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class MfaChallengeInvalidException :
    ApiException(
        ERROR_CODE,
        "This sign-in step has expired. Sign in again.",
        Response.Status.UNAUTHORIZED,
    ) {
    companion object {
        const val ERROR_CODE = "MFA_CHALLENGE_INVALID"
    }
}
