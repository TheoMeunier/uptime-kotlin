package fr.tmenier.api.auth.extensions

import fr.tmenier.api.auth.services.JwtService
import fr.tmenier.platform.web.toUuidOrNull
import org.eclipse.microprofile.jwt.JsonWebToken
import java.util.UUID

fun JsonWebToken.userId(): UUID = UUID.fromString(name)

fun JsonWebToken.sessionId(): UUID? = getClaim<Any?>(JwtService.SESSION_ID_CLAIM)?.toString()?.trim('"').toUuidOrNull()
