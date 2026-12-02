package tmenier.fr.common.exceptions.twofactor

import jakarta.ws.rs.core.Response
import tmenier.fr.common.exceptions.core.ApiException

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
