package fr.tmenier.platform.web

import jakarta.ws.rs.core.Response

class NotFoundException(
    message: String?,
) : ApiException(
        "NOT_FOUND",
        message ?: "The requested resource was not found.",
        Response.Status.NOT_FOUND,
    )
