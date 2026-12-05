package fr.tmenier.api.auth

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.crypto.Base32
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import jakarta.inject.Inject
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tmenier.fr.common.exceptions.common.InvalidCurrentPasswordException
import tmenier.fr.common.exceptions.twofactor.InvalidTwoFactorCodeException
import tmenier.fr.common.exceptions.twofactor.TwoFactorCodeAlreadyUsedException
import tmenier.fr.common.totp.TotpService
import java.time.Instant
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class EnableTwoFactorEndpointTest {
    @Inject
    lateinit var users: UserFixtures

    @Inject
    lateinit var totpService: TotpService

    private val createdIds = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        createdIds.forEach(users::delete)
    }

    @Test
    fun `enabling two-factor without the password is rejected and keeps every session`() {
        val user = userWithPassword()
        val owner = login(user)
        val thief = login(user)
        val secret = setup(thief.token)

        enable(thief.token, mapOf("code" to currentCode(secret)))
            .then()
            .statusCode(400)

        enable(thief.token, mapOf("password" to "not the password", "code" to currentCode(secret)))
            .then()
            .statusCode(400)
            .body("error", equalTo(InvalidCurrentPasswordException.ERROR_CODE))

        assertEquals(setOf(owner.sessionId, thief.sessionId), sessionIds(owner.token))
        twoFactorStatus(owner.token).body("enabled", equalTo(false))
    }

    @Test
    fun `enabling two-factor with the password keeps the session named in the signed token`() {
        val user = userWithPassword()
        val other = login(user)
        val current = login(user)
        val secret = setup(current.token)

        // A forged id in the body must be ignored: the server only trusts the `sid` claim of the access token.
        enable(current.token, mapOf("password" to PASSWORD, "code" to currentCode(secret), "current_session_id" to other.sessionId))
            .then()
            .statusCode(200)
            .header("Cache-Control", "no-store")

        assertEquals(setOf(current.sessionId), sessionIds(current.token))
        twoFactorStatus(current.token).body("enabled", equalTo(true))
    }

    @Test
    fun `a code already used is reported as such on profile actions, a wrong one stays invalid`() {
        val user = userWithPassword()
        val session = login(user)
        val secret = setup(session.token)
        val code = currentCode(secret)

        enable(session.token, mapOf("password" to PASSWORD, "code" to code))
            .then()
            .statusCode(200)

        regenerateRecoveryCodes(session.token, code)
            .then()
            .statusCode(400)
            .body("error", equalTo(TwoFactorCodeAlreadyUsedException.ERROR_CODE))

        regenerateRecoveryCodes(session.token, "000000")
            .then()
            .statusCode(400)
            .body("error", equalTo(InvalidTwoFactorCodeException.ERROR_CODE))
    }

    @Test
    fun `the sessions list flags the current session from the token`() {
        val user = userWithPassword()
        val first = login(user)
        val second = login(user)

        val current =
            given()
                .auth()
                .oauth2(second.token)
                .queryParam("current", first.sessionId)
                .get("/api/auth/sessions")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList<String>("findAll { it.current }.id")

        assertEquals(listOf(second.sessionId), current)
    }

    private data class Session(
        val token: String,
        val sessionId: String,
    )

    private fun userWithPassword(): UserDto = users.user(UserRole.ADMIN, PASSWORD).also { createdIds += it.id }

    private fun login(user: UserDto): Session {
        val body =
            given()
                .contentType(ContentType.JSON)
                .body(mapOf("email" to user.email, "password" to PASSWORD))
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()

        return Session(body.getString("token"), body.getString("session_id"))
    }

    private fun setup(token: String): String =
        given()
            .auth()
            .oauth2(token)
            .post("/api/profile/two-factor/setup")
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getString("secret")

    private fun enable(
        token: String,
        body: Map<String, String>,
    ) = given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(body)
        .post("/api/profile/two-factor/enable")

    private fun regenerateRecoveryCodes(
        token: String,
        code: String,
    ) = given()
        .auth()
        .oauth2(token)
        .contentType(ContentType.JSON)
        .body(mapOf("code" to code))
        .post("/api/profile/two-factor/recovery-codes")

    private fun twoFactorStatus(token: String) =
        given()
            .auth()
            .oauth2(token)
            .get("/api/profile/two-factor")
            .then()
            .statusCode(200)

    private fun sessionIds(token: String): Set<String> =
        given()
            .auth()
            .oauth2(token)
            .get("/api/auth/sessions")
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getList<String>("id")
            .toSet()

    private fun currentCode(secret: String): String = totpService.codeAt(Base32.decode(secret), totpService.stepAt(Instant.now()))

    private companion object {
        const val PASSWORD = "correct horse battery staple"
    }
}
