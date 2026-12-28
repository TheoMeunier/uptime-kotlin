package fr.tmenier.core.notifications.channels.mattermost

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.sun.net.httpserver.HttpServer
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import fr.tmenier.platform.time.DisplayDateFormatter
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.InetSocketAddress
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.Optional
import java.util.UUID

class MattermostNotificationServiceTest {
    private lateinit var server: HttpServer
    private lateinit var content: NotificationContent.Mattermost
    private val http = NotificationHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2), DefaultHttpClientFactory())
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")
    private val clock = Clock.fixed(Instant.parse("2026-12-28T15:04:00Z"), ZoneOffset.UTC)
    private val service = service(Optional.empty())
    private val json = ObjectMapper()

    private var status = 200
    private var answer = "ok"
    private val bodies = mutableListOf<JsonNode>()

    private val failure =
        ProbeResult(ProbeMonitorLogStatus.FAILURE, 120, "expected \"200\", got 503", Instant.parse("2026-12-28T01:00:00Z"), statusCode = 503)

    @BeforeEach
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            bodies.add(json.readTree(exchange.requestBody.readBytes()))
            val bytes = answer.toByteArray()
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        content = NotificationContent.Mattermost(encryption.encrypt("http://127.0.0.1:${server.address.port}/hooks/key"))
    }

    @AfterEach
    fun stop() {
        server.stop(0)
        http.close()
    }

    private fun service(iconUrl: Optional<String>) = MattermostNotificationService(http, DisplayDateFormatter("UTC"), encryption, clock, iconUrl)

    private fun attachment(index: Int = 0) = bodies[index]["attachments"].single()

    @Test
    fun `a failure sends a red attachment linked to the monitored URL`() {
        service.sendFailure(content, probe(), failure)

        val attachment = attachment()
        assertEquals("#DC2626", attachment["color"].asText())
        assertEquals(":x: Service api is FAILURE", attachment["title"].asText())
        assertEquals("https://api.example.com/health", attachment["title_link"].asText())
        assertEquals("expected \"200\", got 503", attachment["text"].asText())
        assertEquals("Service api is FAILURE: expected \"200\", got 503", attachment["fallback"].asText())
        assertEquals("FAILURE", attachment["fields"][0]["value"].asText())
        assertTrue(attachment["fields"][1]["value"].asText().startsWith("28/12/2026 01:00:00"))
        assertNull(bodies.single()["username"])
        assertNull(bodies.single()["channel"])
    }

    @Test
    fun `sends the bot name and the channel when they are set`() {
        service.sendFailure(content.copy(username = "Uptime", channel = "ops-alerts"), probe(), failure)
        service.sendFailure(content.copy(username = " ", channel = ""), probe(), failure)

        assertEquals("Uptime", bodies[0]["username"].asText())
        assertEquals("ops-alerts", bodies[0]["channel"].asText())
        assertNull(bodies[1]["username"])
        assertNull(bodies[1]["channel"])
    }

    @Test
    fun `a recovery is green and gives the downtime`() {
        service.sendSuccess(content, probe(), failure.copy(status = ProbeMonitorLogStatus.SUCCESS, message = ""), Duration.ofMinutes(5))

        assertEquals("#16A34A", attachment()["color"].asText())
        assertTrue(attachment()["title"].asText().startsWith(":white_check_mark: Service api is SUCCESS (down for "))
        assertNull(attachment()["text"])
    }

    @Test
    fun `a degraded service is orange, even when it comes back from an outage`() {
        val degraded = failure.copy(status = ProbeMonitorLogStatus.DEGRADED)
        service.sendDegraded(content, probe(), degraded)
        service.sendSuccess(content, probe(), degraded, null)

        assertEquals("#D97706", attachment(0)["color"].asText())
        assertEquals("#D97706", attachment(1)["color"].asText())
    }

    @Test
    fun `a reminder says that the service is still down`() {
        service.sendReminder(content, probe(), failure, 2)

        assertEquals(":x: Service api is still FAILURE (reminder #2)", attachment()["title"].asText())
    }

    @Test
    fun `an error message cannot mention the whole channel`() {
        service.sendFailure(content, probe(name = "@here"), failure.copy(message = "@channel @all down"))

        val sent = attachment().toString()
        listOf("@channel", "@all", "@here").forEach { assertFalse(it in sent, "$it is still a mention") }
    }

    @Test
    fun `only links to web addresses`() {
        service.sendFailure(content, probe(url = "tcp://db.example.com:5432"), failure)

        assertNull(attachment()["title_link"])
    }

    @Test
    fun `sends a test`() {
        service.sendTest(content)

        assertEquals("#2563EB", attachment()["color"].asText())
        assertEquals(":white_check_mark: Test notification", attachment()["title"].asText())
        assertTrue(attachment()["text"].asText().startsWith("This channel is set up correctly."))
        assertEquals("SUCCESS", attachment()["fields"][0]["value"].asText())
        assertTrue(attachment()["fields"][1]["value"].asText().startsWith("28/12/2026 15:04:00"))
    }

    @Test
    fun `sends the logo only when it is configured`() {
        service.sendTest(content)
        service(Optional.of("https://example.com/logo.png")).sendTest(content)

        assertNull(bodies[0]["icon_url"])
        assertEquals("https://example.com/logo.png", bodies[1]["icon_url"].asText())
    }

    @Test
    fun `surfaces Mattermost's error`() {
        status = 404
        answer = """{"id":"web.incoming_webhook.channel.app_error","message":"Couldn't find the channel.","status_code":404}"""

        val error = assertThrows<IllegalStateException> { service.sendTest(content) }

        assertEquals("Mattermost returned HTTP 404: Couldn't find the channel.", error.message)
    }

    private fun probe(
        name: String = "api",
        url: String = "https://api.example.com/health",
    ) = ProbeDTO(
        id = UUID.fromString("11111111-2222-3333-4444-555555555555"),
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
        url = url,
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
