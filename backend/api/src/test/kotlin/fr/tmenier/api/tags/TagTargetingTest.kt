package fr.tmenier.api.tags

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.incidents.IncidentFixtures
import fr.tmenier.api.maintenances.actions.SaveMaintenanceAction
import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.api.notifications.DeliveryFixtures
import fr.tmenier.api.users.UserFixtures
import fr.tmenier.core.maintenances.service.MaintenanceMaterialiser
import fr.tmenier.databases.maintenances.model.MaintenanceRecurrence
import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.databases.users.model.UserRole
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class TagTargetingTest {
    @Inject
    lateinit var users: UserFixtures

    @Inject
    lateinit var probes: IncidentFixtures

    @Inject
    lateinit var channels: DeliveryFixtures

    @Inject
    lateinit var saveMaintenance: SaveMaintenanceAction

    @Inject
    lateinit var materialiser: MaintenanceMaterialiser

    @Inject
    lateinit var windows: MaintenanceWindowRepository

    @Inject
    lateinit var occurrences: MaintenanceOccurrenceRepository

    @Inject
    lateinit var notifications: NotificationRepository

    @Inject
    lateinit var tags: TagRepository

    @Inject
    lateinit var em: EntityManager

    private val prefix = "it-tag-${UUID.randomUUID().toString().take(8)}"
    private val createdProbes = mutableListOf<UUID>()
    private val createdChannels = mutableListOf<UUID>()
    private val createdWindows = mutableListOf<UUID>()
    private val createdUsers = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        inTransaction { createdWindows.forEach { windows.delete(it) } }
        inTransaction {
            createdProbes.forEach {
                em.createNativeQuery("DELETE FROM probes_notifications_channels WHERE probe_id = :id").setParameter("id", it).executeUpdate()
            }
        }
        createdChannels.forEach(channels::deleteChannel)
        createdProbes.forEach(probes::delete)
        inTransaction { em.createNativeQuery("DELETE FROM tags WHERE name LIKE :like").setParameter("like", "$prefix%").executeUpdate() }
        createdUsers.forEach(users::delete)
    }

    @Test
    fun `a window covers a probe tagged after it was planned, and lets go of it when the tag is removed`() {
        val probe = probe()
        val tag = createTag("prod")
        window(tagIds = listOf(tag))
        assertFalse(underMaintenance(probe))

        updateTag(tag, "prod", probeIds = listOf(probe))
        assertTrue(underMaintenance(probe))

        updateTag(tag, "prod", probeIds = emptyList())
        assertFalse(underMaintenance(probe))
    }

    @Test
    fun `a probe reached directly and through two tags counts once`() {
        val probe = probe()
        val prod = createTag("prod", listOf(probe))
        val database = createTag("database", listOf(probe))
        val window = window(probeIds = listOf(probe), tagIds = listOf(prod, database))

        assertEquals(1, inTransaction { windows.countTargets()[window] })
        val now = Instant.now()
        val seconds = inTransaction { occurrences.sumMaintenanceSecondsByProbe(now.minusSeconds(600), now.plusSeconds(600))[probe] }
        assertTrue(seconds!! <= 1_200, "the downtime is not added up once per tag, got $seconds")
    }

    @Test
    fun `a recurring window that covers no probe yet still gets its occurrences`() {
        val window = window(tagIds = listOf(createTag("later")), recurrence = MaintenanceRecurrence.DAILY)
        inTransaction { occurrences.deleteNotStarted(window, Instant.now()) }

        materialiser.materialiseAll(Instant.now())

        assertTrue(inTransaction { occurrences.findUpcoming(window, Instant.now()).size } > 1)
    }

    @Test
    fun `a channel is alerted for its own probes and for the ones carrying its tags, once`() {
        val both = probe()
        val taggedOnly = probe()
        val other = probe()
        val channel = channels.channel().also(createdChannels::add)
        val tag = createTag("prod", listOf(both, taggedOnly))
        inTransaction {
            tags.assignToNotification(channel, listOf(tag))
            em
                .createNativeQuery("INSERT INTO probes_notifications_channels (probe_id, notification_channel_id) VALUES (:probe, :channel)")
                .setParameter("probe", both)
                .setParameter("channel", channel)
                .executeUpdate()
        }

        assertEquals(listOf(channel), alerted(both))
        assertEquals(listOf(channel), alerted(taggedOnly))
        assertEquals(emptyList<UUID>(), alerted(other))
    }

    @Test
    fun `a tag that is still targeted cannot be deleted`() {
        val tag = createTag("prod")
        val window = window(tagIds = listOf(tag))

        post("/api/tags/$tag/remove", emptyMap()).statusCode(409).body("error", equalTo("TAG_IN_USE"))

        inTransaction { windows.delete(window) }
        post("/api/tags/$tag/remove", emptyMap()).statusCode(204)
    }

    @Test
    fun `two tags cannot have the same name, whatever the case`() {
        createTag("prod")

        post("/api/tags/new", mapOf("name" to "$prefix-PROD")).statusCode(409).body("error", equalTo("TAG_NAME_ALREADY_USED"))
    }

    @Test
    fun `renaming a tag without its probes leaves them as they are`() {
        val probe = probe()
        val tag = createTag("prod", listOf(probe))

        post("/api/tags/$tag/update", mapOf("name" to "$prefix-production")).statusCode(200)

        assertEquals(listOf(probe), inTransaction { tags.probeIdsByTag()[tag] })
    }

    @Test
    fun `an unknown tag is refused`() {
        val request = maintenance(emptyList(), listOf(UUID.randomUUID()), MaintenanceRecurrence.ONCE)

        val error = runCatching { saveMaintenance.execute(request) }.exceptionOrNull()

        assertEquals("Unknown tag", error?.message)
    }

    @Test
    fun `a viewer reads the tags and changes none`() {
        createTag("prod")
        val viewer = token(UserRole.VIEWER)

        given()
            .auth()
            .oauth2(viewer)
            .get("/api/tags")
            .then()
            .statusCode(200)
            .body("name", hasItem("$prefix-prod"))
        post("/api/tags/new", mapOf("name" to "$prefix-other"), viewer).statusCode(403)
    }

    private fun probe(): UUID = probes.probe().also(createdProbes::add)

    private fun createTag(
        name: String,
        probeIds: List<UUID> = emptyList(),
    ): UUID =
        post("/api/tags/new", mapOf("name" to "$prefix-$name", "color" to "RED", "probe_ids" to probeIds))
            .statusCode(200)
            .extract()
            .path<String>("id")
            .let(UUID::fromString)

    private fun updateTag(
        id: UUID,
        name: String,
        probeIds: List<UUID>,
    ) {
        post("/api/tags/$id/update", mapOf("name" to "$prefix-$name", "probe_ids" to probeIds)).statusCode(200)
    }

    private fun window(
        probeIds: List<UUID> = emptyList(),
        tagIds: List<UUID> = emptyList(),
        recurrence: MaintenanceRecurrence = MaintenanceRecurrence.ONCE,
    ): UUID = saveMaintenance.execute(maintenance(probeIds, tagIds, recurrence)).also(createdWindows::add)

    private fun maintenance(
        probes: List<UUID>,
        tags: List<UUID>,
        repeat: MaintenanceRecurrence,
    ) = SaveMaintenanceRequest().apply {
        title = "$prefix window"
        startsAt = Instant.now().minusSeconds(60)
        durationSeconds = 3_600
        recurrence = repeat
        probeIds = probes
        tagIds = tags
    }

    private fun underMaintenance(probe: UUID): Boolean = inTransaction { occurrences.isProbeUnderMaintenance(probe, Instant.now()) }

    private fun alerted(probe: UUID): List<UUID> = inTransaction { notifications.findForProbe(probe).map { it.id } }

    private fun post(
        path: String,
        body: Map<String, Any?>,
        token: String = token(UserRole.ADMIN),
    ): ValidatableResponse =
        given()
            .auth()
            .oauth2(token)
            .contentType(ContentType.JSON)
            .body(body)
            .post(path)
            .then()

    private fun token(role: UserRole): String = users.user(role).also { createdUsers += it.id }.let(users::token)

    private fun <T> inTransaction(block: () -> T): T = QuarkusTransaction.requiringNew().call { block() }
}
