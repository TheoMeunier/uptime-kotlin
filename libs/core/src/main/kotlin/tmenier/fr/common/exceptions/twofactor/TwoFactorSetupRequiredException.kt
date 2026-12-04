package tmenier.fr.common.exceptions.twofactor

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class TwoFactorSetupRequiredException :
    ApiException(
        ERROR_CODE,
        "Start the two-factor setup first.",
        Response.Status.CONFLICT,
    ) {
    companion object {
        const val ERROR_CODE = "TWO_FACTOR_SETUP_REQUIRED"
    }
}
