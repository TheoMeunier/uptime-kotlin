package fr.tmenier.api.auth.exceptions

import fr.tmenier.platform.web.ApiException
import jakarta.ws.rs.core.Response

class InvalidCredentialsException :
    ApiException(
        "INVALID_CREDENTIALS",
        "Invalid email or password",
        Response.Status.UNAUTHORIZED,
    )
