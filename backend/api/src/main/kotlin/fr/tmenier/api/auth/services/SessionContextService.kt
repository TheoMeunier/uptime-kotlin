package fr.tmenier.api.auth.services

import io.vertx.core.http.HttpServerRequest
import jakarta.enterprise.context.RequestScoped
import jakarta.ws.rs.core.HttpHeaders

@RequestScoped
class SessionContextService(
    private val headers: HttpHeaders,
    private val request: HttpServerRequest,
) {
    fun userAgent(): String? = headers.getHeaderString(HttpHeaders.USER_AGENT)?.trim()?.takeIf { it.isNotEmpty() }

    fun ipAddress(): String? =
        ClientAddress.resolve(
            peer = request.remoteAddress()?.host(),
            forwardedFor = headers.getHeaderString("X-Forwarded-For"),
            realIp = headers.getHeaderString("X-Real-IP"),
        )
}
