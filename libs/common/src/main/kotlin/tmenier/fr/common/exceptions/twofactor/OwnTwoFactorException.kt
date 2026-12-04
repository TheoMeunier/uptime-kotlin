package tmenier.fr.common.exceptions.twofactor

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class OwnTwoFactorException :
    ApiException(
        ERROR_CODE,
        "Turn off your own two-factor authentication from your profile.",
        Response.Status.CONFLICT,
    ) {
    companion object {
        const val ERROR_CODE = "OWN_TWO_FACTOR"
    }
}
