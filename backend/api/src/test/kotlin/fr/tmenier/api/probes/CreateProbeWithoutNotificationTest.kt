package fr.tmenier.api.probes

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import jakarta.inject.Inject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class CreateProbeWithoutNotificationTest {
    @Inject
    lateinit var users: UserFixtures

    @Inject
    lateinit var probeRepository: ProbeRepository

    private val createdUsers = mutableListOf<UUID>()
    private val probeName = "no-notification-${UUID.randomUUID()}"

    @AfterEach
    fun cleanUp() {
        createdUsers.forEach(users::delete)
        QuarkusTransaction.requiringNew().run {
            probeRepository.getAll().filter { it.name == probeName }.forEach { probeRepository.delete(it.id) }
        }
    }

    @Test
    fun `a probe can be created without any notification`() {
        val token = users.user(UserRole.ADMIN).also { createdUsers += it.id }.let(users::token)

        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(
                """
                {
                  "protocol": "TCP",
                  "name": "$probeName",
                  "url": "localhost",
                  "tcp_port": 1,
                  "interval": 60,
                  "retry": 1,
                  "interval_retry": 60,
                  "enabled": false,
                  "notifications": []
                }
                """.trimIndent(),
            ).post("/api/probes/new")
            .then()
            .statusCode(200)

        val probe =
            QuarkusTransaction.requiringNew().call {
                probeRepository.getAll().firstOrNull { it.name == probeName }?.also { it.notifications.size }
            }
        assertNotNull(probe)
        assertTrue(probe!!.notifications.isEmpty())
    }
}
