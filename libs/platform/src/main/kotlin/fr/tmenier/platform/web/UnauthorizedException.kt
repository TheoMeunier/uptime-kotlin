package fr.tmenier.platform.web

import jakarta.ws.rs.core.Response

class UnauthorizedException :
    ApiException(
        "UNAUTHORIZED",
        "You are not authorized to perform this action.",
        Response.Status.UNAUTHORIZED,
    )
