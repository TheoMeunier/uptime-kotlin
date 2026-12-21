package fr.tmenier.platform.web

import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.UriInfo
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class WebApplicationExceptionMapper : ExceptionMapper<WebApplicationException> {
    @Context
    private lateinit var uriInfo: UriInfo

    override fun toResponse(exception: WebApplicationException): Response {
        val original = exception.response
        if (original.hasEntity()) {
            return original
        }

        val status = Response.Status.fromStatusCode(original.status)
        return Response
            .fromResponse(original)
            .entity(
                ApiErrorResponse(
                    error = status?.name ?: "HTTP_${original.status}",
                    message = status?.reasonPhrase ?: "The request failed.",
                    path = uriInfo.path,
                ),
            ).type(MediaType.APPLICATION_JSON)
            .build()
    }
}
