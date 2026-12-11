package fr.tmenier.api.auth.services

import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.crypto.Sha256
import io.smallrye.jwt.build.Jwt
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.time.Duration
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class JwtService {
    @ConfigProperty(name = "mp.jwt.verify.issuer", defaultValue = "https://uptime-kotlin.theomeunier.fr")
    private lateinit var jwtIssuer: String

    @Inject
    private lateinit var keyProvider: JwtKeyProvider

    fun generateJwt(
        userId: UUID,
        username: String,
        email: String,
        role: UserRole,
        mustChangePassword: Boolean = false,
        sessionId: UUID? = null,
    ): String {
        val now = Instant.now()

        val claims =
            Jwt
                .claims()
                .subject(userId.toString())
                .issuer(jwtIssuer)
                .issuedAt(now)
                .expiresAt(now.plus(ACCESS_TOKEN_LIFETIME))
                .claim("name", username)
                .claim("email", email)
                .claim("role", role.securityRole)

        if (mustChangePassword) claims.claim(PASSWORD_CHANGE_CLAIM, true)
        if (sessionId != null) claims.claim(SESSION_ID_CLAIM, sessionId.toString())

        return claims.sign(keyProvider.privateKey)
    }

    fun generateRefreshToken(): UUID = UUID.randomUUID()

    fun hashRefreshToken(refreshToken: UUID): String = Sha256.hex(refreshToken.toString())

    companion object {
        val ACCESS_TOKEN_LIFETIME: Duration = Duration.ofMinutes(15)
        const val PASSWORD_CHANGE_CLAIM = "pwd_change"
        const val SESSION_ID_CLAIM = "sid"
    }
}
