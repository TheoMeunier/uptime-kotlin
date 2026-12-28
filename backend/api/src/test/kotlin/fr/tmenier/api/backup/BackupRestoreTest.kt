package fr.tmenier.api.backup

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.path.json.JsonPath
import io.restassured.specification.RequestSpecification
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class BackupRestoreTest {
    @Inject
    lateinit var users: UserFixtures

    @Inject
    lateinit var fixtures: BackupFixtures

    private val prefix = "it-backup-${UUID.randomUUID().toString().take(8)}"

    private val createdUsers = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        fixtures.deleteByPrefix(prefix)
        createdUsers.forEach(users::delete)
    }

    @Test
    fun `a dry run reports what would be created and writes nothing`() {
        val report = restore(file(), dryRun = true)

        assertEquals(listOf("CREATE", "CREATE", "CREATE"), report.getList<String>("items.outcome"))
        assertEquals(true, report.getBoolean("dry_run"))
        assertEquals(0, fixtures.probeCount(prefix))
    }

    @Test
    fun `a restore creates the items and links them through their refs`() {
        restore(file(), dryRun = false)

        assertEquals(1, fixtures.probeCount(prefix))
        assertEquals(listOf("$prefix channel"), fixtures.probeChannels("$prefix monitor"))
        assertEquals(listOf("$prefix monitor"), fixtures.pageProbes(prefix))
    }

    @Test
    fun `the same file again is skipped, or renamed on request`() {
        restore(file(), dryRun = false)

        val skipped = restore(file(), dryRun = false)
        assertEquals(listOf("SKIP", "SKIP", "SKIP"), skipped.getList<String>("items.outcome"))
        assertEquals(1, fixtures.probeCount(prefix))

        val renamed = restore(file(), dryRun = false, onConflict = "rename")
        assertEquals(listOf("RENAME", "RENAME", "RENAME"), renamed.getList<String>("items.outcome"))
        assertEquals(listOf("$prefix channel (2)", "$prefix monitor (2)", "$prefix-2"), renamed.getList<String>("items.new_name"))
        assertEquals(listOf("$prefix channel (2)"), fixtures.probeChannels("$prefix monitor (2)"), "the copy links to the copy")
    }

    @Test
    fun `tags are restored with their links, and reused rather than copied`() {
        val tagged =
            file() +
                mapOf(
                    "tags" to listOf(mapOf("ref" to "tag-1", "name" to "$prefix-prod", "color" to "RED")),
                    "maintenances" to
                        listOf(
                            mapOf(
                                "title" to "$prefix window",
                                "starts_at" to "2030-01-01T00:00:00Z",
                                "duration_seconds" to 3_600,
                                "recurrence" to "ONCE",
                                "timezone" to "UTC",
                                "tags" to listOf("tag-1"),
                            ),
                        ),
                )
        restore(tagged, dryRun = false)

        val renamed = restore(tagged, dryRun = false, onConflict = "rename")
        assertEquals("SKIP", renamed.getString("items.find { it.kind == 'TAG' }.outcome"))

        val backup = download("encrypted")
        val tag = backup.getString("tags.find { it.name == '$prefix-prod' }.ref")
        assertEquals(listOf(tag), backup.getList<String>("maintenances.find { it.title == '$prefix window (2)' }.tags"))
        assertEquals("RED", backup.getString("tags.find { it.name == '$prefix-prod' }.color"))
    }

    @Test
    fun `an invalid item is reported and left out, the others are restored`() {
        val report = restore(file(probeUrl = "not a url"), dryRun = false)

        assertEquals(listOf("CREATE", "ERROR", "CREATE"), report.getList<String>("items.outcome"))
        assertEquals(0, fixtures.probeCount(prefix))
        assertEquals(listOf("UNKNOWN_REFERENCE"), report.getList<String>("items[2].issues.code"), "the link to the left-out monitor is dropped")
    }

    @Test
    fun `secrets are backed up encrypted unless asked in plain text`() {
        restore(file(), dryRun = false)

        val encrypted = download("encrypted").getString("notifications.find { it.name == '$prefix channel' }.app_token")
        val plain = downloadPlain().getString("notifications.find { it.name == '$prefix channel' }.app_token")

        assertTrue(encrypted.startsWith("enc:v2:"), encrypted)
        assertEquals("gotify-secret-token", plain)
    }

    @Test
    fun `a custom webhook keeps its header names and its body, with encrypted header values`() {
        val channel =
            mapOf(
                "ref" to "channel-1",
                "name" to "$prefix webhook",
                "notification_type" to "WEBHOOK",
                "is_default" to false,
                "url" to "https://example.com/hook",
                "method" to "POST",
                "headers" to mapOf("X-Api-Key" to "webhook-secret"),
                "body" to """{"text":"{{message}}"}""",
            )
        val created = restore(mapOf("format" to 1, "notifications" to listOf(channel)), dryRun = false)
        assertEquals(listOf("CREATE"), created.getList<String>("items.outcome"), created.prettify())

        val encrypted = download("encrypted").getMap<String, Any?>("notifications.find { it.name == '$prefix webhook' }")
        val plain = downloadPlain().getMap<String, Any?>("notifications.find { it.name == '$prefix webhook' }")

        assertTrue((encrypted["headers"] as Map<*, *>)["X-Api-Key"].toString().startsWith("enc:v2:"), "$encrypted")
        assertEquals(mapOf("X-Api-Key" to "webhook-secret"), plain["headers"])
        assertEquals("""{"text":"{{message}}"}""", plain["body"])
    }

    @Test
    fun `a backed-up monitor restores as is`() {
        restore(file(), dryRun = false)
        val backup = download("encrypted")
        val document =
            mapOf(
                "format" to 1,
                "notifications" to backup.getList<Map<String, Any?>>("notifications.findAll { it.name == '$prefix channel' }"),
                "probes" to backup.getList<Map<String, Any?>>("probes.findAll { it.name == '$prefix monitor' }"),
            )

        val report = restore(document, dryRun = true, onConflict = "rename")

        assertEquals(listOf("RENAME", "RENAME"), report.getList<String>("items.outcome"), report.prettify())
    }

    @Test
    fun `a backed-up SNMP monitor keeps its host and restores as is`() {
        val backedUp =
            backUpAndRestore(
                mapOf(
                    "protocol" to "SNMP",
                    "host" to "192.0.2.10",
                    "version" to "V2C",
                    "community" to "public",
                    "oid" to "1.3.6.1.2.1.1.3.0",
                ),
            )

        assertEquals("192.0.2.10", backedUp["host"])
    }

    @Test
    fun `a backed-up database monitor leaves out the host derived from its connection string`() {
        val backedUp =
            backUpAndRestore(
                mapOf(
                    "protocol" to "POSTGRESQL",
                    "connection_string" to "postgres://user:secret@db.example.com:5432/app",
                    "query" to "SELECT 1",
                ),
            )

        assertFalse("host" in backedUp, "$backedUp")
    }

    @Test
    fun `a plain-text backup is no longer served by the generic endpoint`() {
        admin()
            .queryParam("secrets", "plain")
            .get("/api/backup")
            .then()
            .statusCode(400)
    }

    @Test
    fun `a viewer can neither back up nor restore`() {
        val viewer = given().auth().oauth2(users.token(UserRole.VIEWER))

        viewer.get("/api/backup").then().statusCode(403)
        viewer.get("/api/backup/plain").then().statusCode(403)
        viewer
            .contentType(ContentType.JSON)
            .body(file())
            .post("/api/backup/restore")
            .then()
            .statusCode(403)
    }

    @Test
    fun `a file from a newer version is refused`() {
        admin()
            .contentType(ContentType.JSON)
            .body(mapOf("format" to 99))
            .post("/api/backup/restore")
            .then()
            .statusCode(400)
    }

    /** Creates the monitor, backs it up, checks that the backup restores, and returns the backed-up monitor. */
    private fun backUpAndRestore(content: Map<String, Any?>): Map<String, Any?> {
        val name = "$prefix monitor"
        val probe =
            mapOf(
                "ref" to "probe-1",
                "name" to name,
                "interval" to 600,
                "interval_retry" to 60,
                "retry" to 1,
                "timeout" to 5,
                "enabled" to false,
            ) + content
        val created = restore(mapOf("format" to 1, "probes" to listOf(probe)), dryRun = false)
        assertEquals(listOf("CREATE"), created.getList<String>("items.outcome"), created.prettify())

        val backedUp = download("encrypted").getMap<String, Any?>("probes.find { it.name == '$name' }")
        val report =
            restore(mapOf("format" to 1, "probes" to listOf(backedUp)), dryRun = false, onConflict = "rename")
        assertEquals(listOf("RENAME"), report.getList<String>("items.outcome"), report.prettify())
        assertEquals(2, fixtures.probeCount(prefix))

        return backedUp
    }

    private fun file(probeUrl: String = "https://example.com/health"): Map<String, Any?> =
        mapOf(
            "format" to 1,
            "notifications" to
                listOf(
                    mapOf(
                        "ref" to "channel-1",
                        "name" to "$prefix channel",
                        "notification_type" to "GOTIFY",
                        "is_default" to false,
                        "server_url" to "https://gotify.example.com",
                        "app_token" to "gotify-secret-token",
                    ),
                ),
            "probes" to
                listOf(
                    mapOf(
                        "ref" to "probe-1",
                        "name" to "$prefix monitor",
                        "protocol" to "HTTP",
                        "url" to probeUrl,
                        "http_code_allowed" to listOf("200-299"),
                        "notification_certificate" to false,
                        "ignore_certificate_errors" to false,
                        "interval" to 600,
                        "interval_retry" to 60,
                        "retry" to 1,
                        "timeout" to 5,
                        "enabled" to false,
                        "notifications" to listOf("channel-1"),
                    ),
                ),
            "status_pages" to
                listOf(
                    mapOf(
                        "ref" to "page-1",
                        "slug" to prefix,
                        "title" to "$prefix page",
                        "groups" to listOf(mapOf("name" to "Services", "probes" to listOf("probe-1"))),
                    ),
                ),
        )

    private fun restore(
        document: Map<String, Any?>,
        dryRun: Boolean,
        onConflict: String = "skip",
    ): JsonPath =
        admin()
            .contentType(ContentType.JSON)
            .queryParam("dry_run", dryRun)
            .queryParam("on_conflict", onConflict)
            .body(document)
            .post("/api/backup/restore")
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()

    private fun download(secrets: String): JsonPath =
        admin()
            .queryParam("secrets", secrets)
            .get("/api/backup")
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()

    private fun downloadPlain(): JsonPath {
        val admin = users.user(UserRole.ADMIN, PASSWORD).also { createdUsers += it.id }
        val token =
            given()
                .contentType(ContentType.JSON)
                .body(mapOf("email" to admin.email, "password" to PASSWORD))
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path<String>("token")

        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(mapOf("password" to PASSWORD))
            .post("/api/auth/confirm-password")
            .then()
            .statusCode(204)

        return given()
            .auth()
            .oauth2(token)
            .get("/api/backup/plain")
            .then()
            .statusCode(200)
            .header("Cache-Control", "no-store")
            .extract()
            .jsonPath()
    }

    private fun admin(): RequestSpecification = given().auth().oauth2(users.token())

    private companion object {
        const val PASSWORD = "correct horse battery staple"
    }
}

@ApplicationScoped
class BackupFixtures(
    private val em: EntityManager,
) {
    @Transactional
    fun probeCount(prefix: String): Int =
        em
            .createQuery("SELECT COUNT(p) FROM ProbeEntity p WHERE p.name LIKE :name", Long::class.javaObjectType)
            .setParameter("name", "$prefix%")
            .singleResult
            .toInt()

    @Transactional
    fun probeChannels(probeName: String): List<String> =
        em
            .createQuery(
                "SELECT n.name FROM ProbeEntity p JOIN p.notifications n WHERE p.name = :name ORDER BY n.name",
                String::class.java,
            ).setParameter("name", probeName)
            .resultList

    @Transactional
    fun pageProbes(slug: String): List<String> =
        em
            .createQuery(
                "SELECT p.name FROM StatusPageEntity s JOIN s.groups g JOIN g.probes p WHERE s.slug = :slug",
                String::class.java,
            ).setParameter("slug", slug)
            .resultList

    @Transactional
    fun deleteByPrefix(prefix: String) {
        val like = "$prefix%"
        em.createNativeQuery("DELETE FROM status_pages WHERE slug LIKE :like").setParameter("like", like).executeUpdate()
        em.createNativeQuery("DELETE FROM maintenance_windows WHERE title LIKE :like").setParameter("like", like).executeUpdate()
        em.createNativeQuery("DELETE FROM tags WHERE name LIKE :like").setParameter("like", like).executeUpdate()
        em
            .createNativeQuery(
                """
                DELETE FROM probes_notifications_channels
                WHERE probe_id IN (SELECT id FROM probes WHERE name LIKE :like)
                   OR notification_channel_id IN (SELECT id FROM notifications_channels WHERE name LIKE :like)
                """.trimIndent(),
            ).setParameter("like", like)
            .executeUpdate()
        em
            .createNativeQuery("DELETE FROM probes_monitors_logs WHERE probe_id IN (SELECT id FROM probes WHERE name LIKE :like)")
            .setParameter("like", like)
            .executeUpdate()
        em.createNativeQuery("DELETE FROM probes WHERE name LIKE :like").setParameter("like", like).executeUpdate()
        em.createNativeQuery("DELETE FROM notifications_channels WHERE name LIKE :like").setParameter("like", like).executeUpdate()
    }
}
