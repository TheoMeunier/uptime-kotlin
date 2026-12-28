package fr.tmenier.core.notifications.channels.webhook

import com.sun.net.httpserver.HttpServer
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import fr.tmenier.platform.time.DisplayDateFormatter
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.time.Duration
import java.time.Instant
import java.util.UUID

class WebhookNotificationServiceTest {
    private lateinit var server: HttpServer
    private lateinit var url: String
    private val http = NotificationHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2), DefaultHttpClientFactory())
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")
    private val service = WebhookNotificationService(http, DisplayDateFormatter("UTC"), encryption)

    private var method: String? = null
    private var query: String? = null
    private var body: String? = null
    private var headers: Map<String, List<String>> = emptyMap()

    private val runAt = Instant.parse("2026-12-28T10:00:00Z")
    private val probe =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "API \"prod\"",
            interval = 60,
            timeout = 5,
            retry = 1,
            intervalRetry = 60,
            enabled = true,
            protocol = ProbeProtocol.TCP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.FAILURE,
            content = ProbeContent.Tcp("db.example.com", 5432),
            url = "db.example.com:5432",
            createdAt = runAt,
            updatedAt = runAt,
        )
    private val failure = ProbeResult(ProbeMonitorLogStatus.FAILURE, 12, "refused & closed", runAt)
    private val success = ProbeResult(ProbeMonitorLogStatus.SUCCESS, 12, "OK", runAt)

    @BeforeEach
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            method = exchange.requestMethod
            query = exchange.requestURI.rawQuery
            headers = exchange.requestHeaders.toMap()
            body = exchange.requestBody.readBytes().decodeToString()
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.start()
        url = "http://127.0.0.1:${server.address.port}/hook"
    }

    @AfterEach
    fun stop() {
        server.stop(0)
        http.close()
    }

    private fun header(name: String) = headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

    @Test
    fun `keeps the default JSON body when none is set`() {
        service.sendFailure(NotificationContent.Webhook(HttpMethod.POST, url), probe, failure)

        assertEquals(listOf("application/json"), header("Content-Type"))
        assertEquals(
            """
            {
                "name": "API \"prod\"",
                "status": "FAILURE",
                "event": "FAILURE",
                "reminderIndex": 0,
                "downtimeSeconds": null,
                "message": "refused & closed",
                "runAt": "2026-12-28T10:00:00Z"
            }
            """.trimIndent(),
            body,
        )
    }

    @Test
    fun `sends the custom JSON body and the decrypted headers`() {
        val content =
            NotificationContent.Webhook(
                HttpMethod.PUT,
                url,
                headers = mapOf("X-Api-Key" to encryption.encrypt("secret"), "Title" to "{{name}} {{event}}"),
                body = """{"text":"{{name}} {{url}}","for":{{downtimeSeconds}},"human":"{{downtime}}"}""",
            )

        service.sendSuccess(content, probe, success, Duration.ofSeconds(90))

        assertEquals("PUT", method)
        assertEquals("""{"text":"API \"prod\" db.example.com:5432","for":90,"human":"1m 30s"}""", body)
        assertEquals(listOf("secret"), header("X-Api-Key"))
        assertEquals(listOf("API \"prod\" RECOVERY"), header("Title"))
    }

    @Test
    fun `a content type header replaces the default one and encodes a form`() {
        val content =
            NotificationContent.Webhook(
                HttpMethod.POST,
                url,
                headers = mapOf("content-type" to "application/x-www-form-urlencoded"),
                body = "token=abc&message={{message}}",
            )

        service.sendReminder(content, probe, failure, 2)

        assertEquals(listOf("application/x-www-form-urlencoded"), header("Content-Type"))
        assertEquals("token=abc&message=refused%20%26%20closed", body)
    }

    @Test
    fun `a GET carries the variables in its URL and no body`() {
        service.sendFailure(NotificationContent.Webhook(HttpMethod.GET, "$url?user=1&msg={{message}}"), probe, failure)

        assertEquals("GET", method)
        assertEquals("user=1&msg=refused%20%26%20closed", query)
        assertEquals("", body)
    }

    @Test
    fun `a degraded service is a problem and a test is a recovery`() {
        val content = NotificationContent.Webhook(HttpMethod.POST, url, body = "{{#problem}}trigger{{/problem}}{{#recovery}}resolve{{/recovery}}")

        service.sendDegraded(content, probe, failure)
        assertEquals("trigger", body)

        service.sendTest(content)
        assertEquals("resolve", body)
    }

    @Test
    fun `leaves no known variable behind`() {
        val names = listOf("name", "url", "status", "event", "message", "date", "runAt", "downtime", "downtimeSeconds", "reminderIndex")

        service.sendFailure(NotificationContent.Webhook(HttpMethod.POST, url, body = names.joinToString { "{{$it}}" }), probe, failure)

        assertTrue("{{" !in body!!, body)
    }
}
