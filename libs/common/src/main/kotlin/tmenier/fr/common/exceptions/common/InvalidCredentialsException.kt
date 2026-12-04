package tmenier.fr.common.exceptions.common

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class InvalidCredentialsException :
    ApiException(
        "INVALID_CREDENTIALS",
        "Invalid email or password",
        Response.Status.UNAUTHORIZED,
    )
