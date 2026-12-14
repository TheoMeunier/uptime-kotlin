package fr.tmenier.api.deployments

import com.fasterxml.jackson.databind.ObjectMapper
import fr.tmenier.api.encryption.SecretReEncryptionService
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.platform.crypto.EncryptionService
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class KeyRotationProfile :
    DeploymentProfile(
        mapOf(
            "scheduler.strategy" to "none",
            "scheduler.worker.name" to "it-key-rotation",
            "encryption.previous-master-keys" to SecretReEncryptionTest.PREVIOUS_MASTER_KEY,
        ),
    )

@QuarkusTest
@TestProfile(KeyRotationProfile::class)
class SecretReEncryptionTest {
    @Inject
    lateinit var service: SecretReEncryptionService

    @Inject
    lateinit var encryptionService: EncryptionService

    @Inject
    lateinit var fixtures: NotificationChannelFixtures

    @Inject
    lateinit var plainFixtures: PlainSecretFixtures

    private val created = mutableListOf<UUID>()
    private val createdProbes = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        created.forEach(fixtures::delete)
        createdProbes.forEach(plainFixtures::deleteProbe)
    }

    private fun assertEncrypted(
        expected: String,
        stored: String?,
    ) {
        assertTrue(encryptionService.isEncryptedWithCurrentKey(stored!!), stored)
        assertEquals(expected, encryptionService.decrypt(stored))
    }

    @Test
    fun `HTTP monitor headers and credentials stored in plain text are encrypted once`() {
        val probe =
            plainFixtures
                .createHttpProbe(
                    """{"url":"https://example.com/health","headers":{"Authorization":"Bearer abc"},"body":"payload",""" +
                        """"authentication":{"type":"BASIC","username":"monitor","password":"p4ss"},""" +
                        """"steps":[{"name":"login","url":"https://example.com/login","headers":{"X-Api-Key":"key"},""" +
                        """"authentication":{"type":"BEARER","token":"tok"}}]}""",
                ).also(createdProbes::add)

        val report = service.reEncryptAll()!!

        assertTrue(report.encryptedPlain >= 4, report.toString())
        assertEncrypted("Bearer abc", plainFixtures.probeField(probe, "headers", "Authorization"))
        assertEquals("payload", plainFixtures.probeField(probe, "body"))
        assertEncrypted("p4ss", plainFixtures.probeField(probe, "authentication", "password"))
        assertEquals("monitor", plainFixtures.probeField(probe, "authentication", "username"))
        assertEquals("https://example.com/health", plainFixtures.probeField(probe, "url"))
        assertEncrypted("key", plainFixtures.probeField(probe, "steps", "0", "headers", "X-Api-Key"))
        assertEncrypted("tok", plainFixtures.probeField(probe, "steps", "0", "authentication", "token"))

        val storedHeader = plainFixtures.probeField(probe, "headers", "Authorization")
        service.reEncryptAll()

        assertEquals(storedHeader, plainFixtures.probeField(probe, "headers", "Authorization"))
    }

    @Test
    fun `secrets written with the previous master key are rewritten with the current one`() {
        val previous = EncryptionService(PREVIOUS_MASTER_KEY)
        val id = fixtures.create("""{"bot_token":"${previous.encrypt("bot-secret")}","chat_id":"42"}""").also(created::add)

        service.reEncryptAll()

        val token = fixtures.field(id, "bot_token")
        assertTrue(encryptionService.isEncryptedWithCurrentKey(token), token)
        assertEquals("bot-secret", encryptionService.decrypt(token))
        assertEquals("42", fixtures.field(id, "chat_id"))
    }

    @Test
    fun `secrets no configured key can decrypt are reported and left as they are`() {
        val stored = EncryptionService(UNKNOWN_MASTER_KEY).encrypt("bot-secret")
        val id = fixtures.create("""{"bot_token":"$stored","chat_id":"42"}""").also(created::add)

        val report = service.reEncryptAll()!!

        assertTrue("notifications_channels $id/bot_token" in report.unreadable, report.unreadable.toString())
        assertEquals(stored, fixtures.field(id, "bot_token"))
    }

    companion object {
        const val PREVIOUS_MASTER_KEY = "previous-master-key-of-at-least-32-bytes"
        const val UNKNOWN_MASTER_KEY = "unknown-master-key-of-at-least-32-bytes!"
    }
}

@ApplicationScoped
class NotificationChannelFixtures {
    @Inject
    lateinit var em: EntityManager

    @Transactional
    fun create(content: String): UUID =
        UUID.randomUUID().also { id ->
            em
                .createNativeQuery("INSERT INTO notifications_channels (id, name, content) VALUES (:id, 'it-key-rotation', CAST(:content AS jsonb))")
                .setParameter("id", id)
                .setParameter("content", content)
                .executeUpdate()
        }

    @Transactional
    fun field(
        id: UUID,
        name: String,
    ): String =
        em
            .createNativeQuery("SELECT content ->> :name FROM notifications_channels WHERE id = :id")
            .setParameter("name", name)
            .setParameter("id", id)
            .singleResult as String

    @Transactional
    fun delete(id: UUID) {
        em.createNativeQuery("DELETE FROM notifications_channels WHERE id = :id").setParameter("id", id).executeUpdate()
    }
}

@ApplicationScoped
class PlainSecretFixtures {
    @Inject
    lateinit var em: EntityManager

    @Inject
    lateinit var objectMapper: ObjectMapper

    @Transactional
    fun createHttpProbe(content: String): UUID {
        val probe =
            ProbeEntity().apply {
                id = UUID.randomUUID()
                name = "it-plain-secrets-$id"
                interval = 3_600
                timeout = 5
                retry = 0
                intervalRetry = 60
                enabled = false
                protocol = ProbeProtocol.HTTP
                this.content = objectMapper.readTree(content)
                regionsOrder = objectMapper.valueToTree(emptyList<String>())
                nextCheckAt = Instant.now()
            }
        em.persist(probe)
        return probe.id
    }

    @Transactional
    fun probeField(
        id: UUID,
        vararg path: String,
    ): String? = field("probes", id, path)

    private fun field(
        table: String,
        id: UUID,
        path: Array<out String>,
    ): String? =
        em
            .createNativeQuery("SELECT content #>> CAST(:path AS text[]) FROM $table WHERE id = :id")
            .setParameter("path", path.joinToString(",", "{", "}"))
            .setParameter("id", id)
            .singleResult as String?

    @Transactional
    fun deleteProbe(id: UUID) {
        em.createNativeQuery("DELETE FROM probes WHERE id = :id").setParameter("id", id).executeUpdate()
    }
}
