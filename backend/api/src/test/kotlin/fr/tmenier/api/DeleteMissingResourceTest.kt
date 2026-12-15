package fr.tmenier.api

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import jakarta.inject.Inject
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class DeleteMissingResourceTest {
    @Inject
    lateinit var users: UserFixtures

    private val createdIds = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        createdIds.forEach(users::delete)
    }

    @Test
    fun `deleting a missing resource returns 404`() {
        val admin = users.user(UserRole.ADMIN).also { createdIds += it.id }
        val token = users.token(admin)
        val id = UUID.randomUUID()

        listOf(
            "/api/probes/$id/remove",
            "/api/maintenances/$id/remove",
            "/api/notifications/$id/remove",
            "/api/status-pages/$id/remove",
            "/api/announcements/$id/remove",
            "/api/users/$id/remove",
            "/api/tags/$id/remove",
        ).forEach { path ->
            given()
                .auth()
                .oauth2(token)
                .contentType(ContentType.JSON)
                .body("{}")
                .post(path)
                .then()
                .statusCode(404)
                .body("error", equalTo("NOT_FOUND"))
        }
    }
}
