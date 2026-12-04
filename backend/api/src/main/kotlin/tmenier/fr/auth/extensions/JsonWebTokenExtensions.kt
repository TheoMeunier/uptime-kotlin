package tmenier.fr.auth.extensions

import fr.tmenier.platform.web.toUuidOrNull
import org.eclipse.microprofile.jwt.JsonWebToken
import tmenier.fr.auth.services.JwtService
import java.util.UUID

fun JsonWebToken.userId(): UUID = UUID.fromString(name)

fun JsonWebToken.sessionId(): UUID? = getClaim<Any?>(JwtService.SESSION_ID_CLAIM)?.toString()?.trim('"').toUuidOrNull()
