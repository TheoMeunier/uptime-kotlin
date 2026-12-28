package fr.tmenier.core.notifications.channels

import com.sun.net.httpserver.HttpServer
import fr.tmenier.core.notifications.channels.discord.DiscordNotificationService
import fr.tmenier.core.notifications.channels.mattermost.MattermostNotificationService
import fr.tmenier.core.notifications.channels.slack.SlackNotificationService
import fr.tmenier.core.notifications.channels.teams.TeamsNotificationService
import fr.tmenier.core.notifications.channels.webhook.WebhookNotificationService
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import fr.tmenier.platform.time.DisplayDateFormatter
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.time.Clock
import java.time.Duration
import java.util.Optional
import java.util.concurrent.CopyOnWriteArrayList

class WebhookUrlDecryptionTest {
    private lateinit var server: HttpServer
    private lateinit var url: String
    private val paths = CopyOnWriteArrayList<String>()
    private val http = NotificationHttpClient(Duration.ofSeconds(2), Duration.ofSeconds(2), DefaultHttpClientFactory())
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")
    private val dates = DisplayDateFormatter("UTC")

    @BeforeEach
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            paths += exchange.requestURI.path
            exchange.requestBody.readBytes()
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.start()
        url = "http://127.0.0.1:${server.address.port}/hook/secret-token"
    }

    @AfterEach
    fun stop() {
        server.stop(0)
        http.close()
    }

    private fun assertDeliveredToRealUrl(send: (String) -> Unit) {
        send(encryption.encrypt(url))
        send(url)
        assertEquals(listOf("/hook/secret-token", "/hook/secret-token"), paths)
    }

    @Test
    fun `discord posts to the decrypted webhook URL and still accepts a plain one`() =
        assertDeliveredToRealUrl { DiscordNotificationService(http, encryption).sendTest(NotificationContent.Discord(it, null)) }

    @Test
    fun `slack posts to the decrypted webhook URL and still accepts a plain one`() =
        assertDeliveredToRealUrl { SlackNotificationService(http, dates, encryption).sendTest(NotificationContent.Slack(it, null)) }

    @Test
    fun `teams posts to the decrypted webhook URL and still accepts a plain one`() =
        assertDeliveredToRealUrl { TeamsNotificationService(http, dates, encryption).sendTest(NotificationContent.Teams(it, null)) }

    @Test
    fun `mattermost posts to the decrypted webhook URL and still accepts a plain one`() =
        assertDeliveredToRealUrl {
            MattermostNotificationService(http, dates, encryption, Clock.systemUTC(), Optional.empty()).sendTest(NotificationContent.Mattermost(it))
        }

    @Test
    fun `generic webhook calls the decrypted URL and still accepts a plain one`() =
        assertDeliveredToRealUrl { WebhookNotificationService(http, dates, encryption).sendTest(NotificationContent.Webhook(HttpMethod.POST, it)) }
}
