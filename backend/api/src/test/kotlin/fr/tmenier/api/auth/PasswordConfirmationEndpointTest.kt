package fr.tmenier.api.auth

import fr.tmenier.api.auth.exceptions.InvalidCurrentPasswordException
import fr.tmenier.api.auth.exceptions.PasswordConfirmationRequiredException
import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.Response
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class PasswordConfirmationEndpointTest {
    @Inject
    lateinit var users: UserFixtures

    @Inject
    lateinit var sessions: PasswordConfirmationFixtures

    private val createdIds = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        createdIds.forEach(users::delete)
    }

    @Test
    fun `a protected action asks for the password until it is confirmed on the session`() {
        val session = login(admin())

        protectedAction(session.token)
            .then()
            .statusCode(403)
            .body("error", equalTo(PasswordConfirmationRequiredException.ERROR_CODE))

        confirm(session.token, "not the password")
            .then()
            .statusCode(400)
            .body("error", equalTo(InvalidCurrentPasswordException.ERROR_CODE))
        protectedAction(session.token).then().statusCode(403)

        confirm(session.token, PASSWORD).then().statusCode(204)
        protectedAction(session.token).then().statusCode(200)
    }

    @Test
    fun `a confirmation is only valid on its own session`() {
        val user = admin()
        val confirmed = login(user)
        val other = login(user)

        confirm(confirmed.token, PASSWORD).then().statusCode(204)

        protectedAction(confirmed.token).then().statusCode(200)
        protectedAction(other.token)
            .then()
            .statusCode(403)
            .body("error", equalTo(PasswordConfirmationRequiredException.ERROR_CODE))
    }

    @Test
    fun `a confirmation expires after 15 minutes`() {
        val session = login(admin())
        confirm(session.token, PASSWORD).then().statusCode(204)

        sessions.confirmedMinutesAgo(UUID.fromString(session.sessionId), 14)
        protectedAction(session.token).then().statusCode(200)

        sessions.confirmedMinutesAgo(UUID.fromString(session.sessionId), 16)
        protectedAction(session.token)
            .then()
            .statusCode(403)
            .body("error", equalTo(PasswordConfirmationRequiredException.ERROR_CODE))
    }

    @Test
    fun `an access token without a session can not confirm its password`() {
        val user = admin()
        val token = users.token(user)

        confirm(token, PASSWORD).then().statusCode(400)
        protectedAction(token).then().statusCode(403)
    }

    private fun admin(): UserDto = users.user(UserRole.ADMIN, PASSWORD).also { createdIds += it.id }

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

    private fun confirm(
        token: String,
        password: String,
    ): Response =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(mapOf("password" to password))
            .post("/api/auth/confirm-password")

    private fun protectedAction(token: String): Response = given().auth().oauth2(token).get("/api/backup/plain")

    private data class Session(
        val token: String,
        val sessionId: String,
    )

    private companion object {
        const val PASSWORD = "correct horse battery staple"
    }
}

@ApplicationScoped
class PasswordConfirmationFixtures(
    private val em: EntityManager,
) {
    @Transactional
    fun confirmedMinutesAgo(
        sessionId: UUID,
        minutes: Long,
    ) {
        em
            .createNativeQuery("UPDATE refresh_token SET password_confirmed_at = now() - make_interval(mins => :minutes) WHERE id = :id")
            .setParameter("minutes", minutes.toInt())
            .setParameter("id", sessionId)
            .executeUpdate()
    }
}
