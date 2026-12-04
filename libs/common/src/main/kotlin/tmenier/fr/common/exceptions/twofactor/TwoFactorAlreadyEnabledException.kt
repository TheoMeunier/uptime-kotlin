package tmenier.fr.common.exceptions.twofactor

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class TwoFactorAlreadyEnabledException :
    ApiException(
        ERROR_CODE,
        "Two-factor authentication is already on.",
        Response.Status.CONFLICT,
    ) {
    companion object {
        const val ERROR_CODE = "TWO_FACTOR_ALREADY_ENABLED"
    }
}
