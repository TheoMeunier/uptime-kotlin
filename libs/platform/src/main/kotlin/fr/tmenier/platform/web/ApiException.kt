package fr.tmenier.platform.web

import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.UriInfo
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

open class ApiException(
    val errorCode: String,
    override val message: String,
    val httpStatus: Response.Status,
) : RuntimeException(message)

@Provider
class ApiExceptionMapper : ExceptionMapper<ApiException> {
    @Context
    private lateinit var uriInfo: UriInfo

    override fun toResponse(exception: ApiException): Response =
        Response
            .status(exception.httpStatus)
            .entity(
                ApiErrorResponse(
                    error = exception.errorCode,
                    message = exception.message,
                    path = uriInfo.path,
                ),
            ).type(MediaType.APPLICATION_JSON)
            .build()
}
