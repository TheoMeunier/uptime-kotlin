package fr.tmenier.platform.web

import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.UriInfo
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class ConstraintViolationExceptionMapper : ExceptionMapper<ConstraintViolationException> {
    @Context
    private lateinit var uriInfo: UriInfo

    override fun toResponse(exception: ConstraintViolationException): Response =
        Response
            .status(Response.Status.BAD_REQUEST)
            .entity(
                ApiErrorResponse(
                    error = ERROR_CODE,
                    message = MESSAGE,
                    path = uriInfo.path,
                    violations =
                        exception.constraintViolations
                            .map { ApiViolation(field = it.propertyPath.toString(), message = it.message) }
                            .sortedWith(compareBy(ApiViolation::field, ApiViolation::message)),
                ),
            ).type(MediaType.APPLICATION_JSON)
            .build()

    companion object {
        const val ERROR_CODE = "VALIDATION_FAILED"
        const val MESSAGE = "The request is invalid."
    }
}
