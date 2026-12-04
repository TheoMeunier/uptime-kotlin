package tmenier.fr.common.exceptions.twofactor

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class TwoFactorCodeAlreadyUsedException :
    ApiException(
        ERROR_CODE,
        "This verification code was already used. Wait for the next one.",
        Response.Status.BAD_REQUEST,
    ) {
    companion object {
        const val ERROR_CODE = "TWO_FACTOR_CODE_ALREADY_USED"
    }
}
