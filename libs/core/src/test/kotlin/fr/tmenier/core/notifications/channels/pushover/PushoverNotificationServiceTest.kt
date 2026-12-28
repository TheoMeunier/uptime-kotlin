package fr.tmenier.core.notifications.channels.pushover

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.sun.net.httpserver.HttpServer
import fr.tmenier.core.notifications.exceptions.NotificationRateLimitedException
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.InetSocketAddress
import java.time.Duration
import java.time.Instant
import java.util.UUID

class PushoverNotificationServiceTest {
    private lateinit var server: HttpServer
    private lateinit var service: PushoverNotificationService
    private val http = NotificationHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2), DefaultHttpClientFactory())
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")
    private val json = ObjectMapper()

    private var messageStatus = 200
    private var cancelStatus = 200
    private var answer = """{"status":1,"request":"r"}"""
    private val calls = mutableListOf<Pair<String, JsonNode>>()

    private val probeId = UUID.fromString("11111111-2222-3333-4444-555555555555")
    private val failure =
        ProbeResult(ProbeMonitorLogStatus.FAILURE, 120, "expected \"200\", got 503", Instant.parse("2026-12-28T01:00:00Z"), statusCode = 503)
    private val success = failure.copy(status = ProbeMonitorLogStatus.SUCCESS, message = "OK")
    private val emergency = NotificationContent.Pushover("AppToken123", "UserKey123", "emergency", 30, 7200)

    @BeforeEach
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.path
            calls.add(path to json.readTree(exchange.requestBody.readBytes()))
            val bytes = answer.toByteArray()
            exchange.sendResponseHeaders(if ("cancel_by_tag" in path) cancelStatus else messageStatus, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        service = PushoverNotificationService(http, encryption, "http://127.0.0.1:${server.address.port}/1/")
    }

    @AfterEach
    fun stop() {
        server.stop(0)
        http.close()
    }

    @Test
    fun `a failure sends an emergency alert tagged with the probe`() {
        service.sendFailure(emergency, probe(), failure)

        val (path, body) = calls.single()
        assertEquals("/1/messages.json", path)
        assertEquals("AppToken123", body["token"].asText())
        assertEquals("UserKey123", body["user"].asText())
        assertEquals("Service api is FAILURE", body["title"].asText())
        assertEquals("expected \"200\", got 503", body["message"].asText())
        assertEquals(2, body["priority"].asInt())
        assertEquals(30, body["retry"].asInt())
        assertEquals(7200, body["expire"].asInt())
        assertEquals(failure.runAt.epochSecond, body["timestamp"].asLong())
        assertEquals("https://api.example.com/health", body["url"].asText())
        assertTrue(body["tags"].asText().startsWith("uptime-kotlin-$probeId-"))
    }

    @Test
    fun `an emergency without settings uses the default repeat`() {
        service.sendFailure(NotificationContent.Pushover("t", "u"), probe(), failure)

        val body = calls.single().second
        assertEquals(2, body["priority"].asInt())
        assertEquals(60, body["retry"].asInt())
        assertEquals(3600, body["expire"].asInt())
    }

    @Test
    fun `a recovery cancels the repeats of the alert, then announces the recovery`() {
        service.sendFailure(emergency, probe(), failure)
        service.sendSuccess(emergency, probe(), success, Duration.ofMinutes(5))

        val tag = calls[0].second["tags"].asText()
        assertEquals("/1/receipts/cancel_by_tag/$tag.json", calls[1].first)
        assertEquals("AppToken123", calls[1].second["token"].asText())
        assertEquals("/1/messages.json", calls[2].first)
        assertEquals(0, calls[2].second["priority"].asInt())
        assertNull(calls[2].second["retry"])
        assertEquals(3, calls.size)
    }

    @Test
    fun `a high priority alert has nothing to cancel`() {
        val high = NotificationContent.Pushover("t", "u", "high", 30, 7200)
        service.sendFailure(high, probe(), failure)
        service.sendSuccess(high, probe(), success, null)

        assertEquals(listOf("/1/messages.json", "/1/messages.json"), calls.map { it.first })
        assertEquals(1, calls[0].second["priority"].asInt())
        assertNull(calls[0].second["retry"])
        assertNull(calls[0].second["tags"])
    }

    @Test
    fun `a cancellation that fails for now holds the recovery message for the retry`() {
        cancelStatus = 503

        assertThrows<IllegalStateException> { service.sendSuccess(emergency, probe(), success, null) }
        assertEquals(1, calls.size)
    }

    @Test
    fun `a rate limited cancellation is retried later`() {
        cancelStatus = 429

        assertThrows<NotificationRateLimitedException> { service.sendSuccess(emergency, probe(), success, null) }
        assertEquals(1, calls.size)
    }

    @Test
    fun `a cancellation refused for good does not block the recovery message`() {
        cancelStatus = 400

        service.sendSuccess(emergency, probe(), success, null)
        assertEquals("/1/messages.json", calls[1].first)
    }

    @Test
    fun `a reminder replaces the previous alert, even when the cancellation fails`() {
        cancelStatus = 503

        service.sendReminder(emergency, probe(), failure, 2)

        assertTrue("cancel_by_tag" in calls[0].first)
        assertEquals("Service api is still FAILURE (reminder #2)", calls[1].second["title"].asText())
        assertEquals(2, calls[1].second["priority"].asInt())
    }

    @Test
    fun `two recipients of the same application do not share a tag`() {
        assertNotEquals(service.tag(emergency, probe()), service.tag(emergency.copy(userKey = "Other"), probe()))
    }

    @Test
    fun `the tag stays the same when the key is encrypted again`() {
        val first = emergency.copy(userKey = encryption.encrypt("UserKey123"))
        val second = emergency.copy(userKey = encryption.encrypt("UserKey123"))

        assertEquals(service.tag(first, probe()), service.tag(second, probe()))
    }

    @Test
    fun `a degraded service never rings as an emergency`() {
        service.sendDegraded(emergency, probe(), failure.copy(status = ProbeMonitorLogStatus.DEGRADED))

        assertEquals(0, calls.single().second["priority"].asInt())
    }

    @Test
    fun `the test never rings as an emergency`() {
        service.sendTest(emergency)

        val body = calls.single().second
        assertEquals(0, body["priority"].asInt())
        assertEquals("Test notification", body["message"].asText())
    }

    @Test
    fun `surfaces Pushover's error without the keys`() {
        messageStatus = 400
        answer = """{"user":"invalid","errors":["user UserKey123 is invalid for AppToken123"],"status":0}"""

        val error = assertThrows<IllegalStateException> { service.sendFailure(emergency, probe(), failure) }

        assertEquals("Pushover returned HTTP 400: user *** is invalid for ***", error.message)
    }

    @Test
    fun `keeps the message within Pushover's limits and never sends it empty`() {
        service.sendFailure(emergency, probe(name = "n".repeat(300)), failure.copy(message = "x".repeat(5000)))
        service.sendFailure(emergency, probe(), failure.copy(message = ""))

        assertEquals(250, calls[0].second["title"].asText().length)
        assertEquals(1024, calls[0].second["message"].asText().length)
        assertEquals("Status: FAILURE", calls[1].second["message"].asText())
    }

    private fun probe(name: String = "api") =
        ProbeDTO(
            id = probeId,
            name = name,
            interval = 60,
            timeout = 10,
            retry = 0,
            intervalRetry = 60,
            enabled = true,
            protocol = ProbeProtocol.HTTP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.FAILURE,
            content = CONTENT,
            url = "https://api.example.com/health",
            createdAt = Instant.EPOCH,
            updatedAt = Instant.EPOCH,
        )

    private companion object {
        val CONTENT: ProbeContent =
            ProbeContent.Http(
                url = "https://api.example.com/health",
                notificationCertified = false,
                ignoreCertificateErrors = false,
                httpCodeAllowed = emptyList(),
            )
    }
}
