package fr.tmenier.platform.web

import jakarta.ws.rs.core.Response

class BadRequestException(
    message: String?,
) : ApiException(
        "BAD_REQUEST",
        message ?: "Bad request.",
        Response.Status.BAD_REQUEST,
    )
