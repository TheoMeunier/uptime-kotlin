package fr.tmenier.api

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import jakarta.inject.Inject
import org.hamcrest.Matchers.endsWith
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasItem
import org.hamcrest.Matchers.notNullValue
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Every error of the API, whatever raised it, has the ApiErrorResponse shape the front reads.
 */
@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class ErrorFormatTest {
    @Inject
    lateinit var users: UserFixtures

    private val createdIds = mutableListOf<UUID>()
    private lateinit var token: String

    @BeforeEach
    fun signIn() {
        val admin = users.user(UserRole.ADMIN).also { createdIds += it.id }
        token = users.token(admin)
    }

    @AfterEach
    fun cleanUp() {
        createdIds.forEach(users::delete)
    }

    @Test
    fun `a business not-found error carries its message`() {
        request()
            .post("/api/probes/${UUID.randomUUID()}/check-now")
            .then()
            .apiError(404, "NOT_FOUND")
            .body("message", equalTo("Probe not found"))
    }

    @Test
    fun `a validation error lists the violations`() {
        request()
            .body(mapOf("name" to ""))
            .post("/api/tags/new")
            .then()
            .apiError(400, "VALIDATION_FAILED")
            .body("violations.field", hasItem(endsWith("name")))
            .body("violations.message", hasItem("Name is required"))
    }

    @Test
    fun `a malformed identifier is a bad request`() {
        request()
            .post("/api/tags/not-a-uuid/remove")
            .then()
            .apiError(400, "BAD_REQUEST")
    }

    @Test
    fun `an unknown route is a not found`() {
        request()
            .get("/api/does-not-exist")
            .then()
            .apiError(404, "NOT_FOUND")
    }

    @Test
    fun `a wrong method is a method not allowed`() {
        request()
            .delete("/api/tags")
            .then()
            .apiError(405, "METHOD_NOT_ALLOWED")
    }

    private fun request() =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body("{}")

    private fun ValidatableResponse.apiError(
        status: Int,
        code: String,
    ): ValidatableResponse =
        statusCode(status)
            .contentType(startsWith("application/json"))
            .body("error", equalTo(code))
            .body("message", notNullValue())
            .body("timestamp", notNullValue())
}
