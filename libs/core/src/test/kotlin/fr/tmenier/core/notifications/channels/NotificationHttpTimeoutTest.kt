package fr.tmenier.core.notifications.channels

import com.sun.net.httpserver.HttpServer
import fr.tmenier.core.notifications.channels.discord.DiscordNotificationService
import fr.tmenier.core.notifications.channels.gotify.GotifyNotificationService
import fr.tmenier.core.notifications.channels.matrix.MatrixNotificationService
import fr.tmenier.core.notifications.channels.mattermost.MattermostNotificationService
import fr.tmenier.core.notifications.channels.ntfy.NtfyNotificationService
import fr.tmenier.core.notifications.channels.pagerduty.PagerDutyNotificationService
import fr.tmenier.core.notifications.channels.pushover.PushoverNotificationService
import fr.tmenier.core.notifications.channels.slack.SlackNotificationService
import fr.tmenier.core.notifications.channels.teams.TeamsNotificationService
import fr.tmenier.core.notifications.channels.telegram.TelegramNotificationService
import fr.tmenier.core.notifications.channels.webhook.WebhookNotificationService
import fr.tmenier.core.notifications.channels.webpush.WebPushCrypto
import fr.tmenier.core.notifications.channels.webpush.WebPushNotificationService
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.dtos.WebPushSubscription
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import fr.tmenier.platform.time.DisplayDateFormatter
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.InetSocketAddress
import java.net.http.HttpTimeoutException
import java.time.Clock
import java.time.Duration
import java.util.Optional
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class NotificationHttpTimeoutTest {
    private lateinit var server: HttpServer
    private val release = CountDownLatch(1)
    private val http = NotificationHttpClient(Duration.ofSeconds(2), Duration.ofMillis(300), DefaultHttpClientFactory())
    private lateinit var url: String
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")

    @BeforeEach
    fun startHangingServer() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = Executors.newCachedThreadPool()
        server.createContext("/") { exchange ->
            release.await()
            exchange.close()
        }
        server.start()
        url = "http://127.0.0.1:${server.address.port}/hook"
    }

    @AfterEach
    fun stop() {
        release.countDown()
        server.stop(0)
        http.close()
    }

    private fun assertTimesOut(send: () -> Unit) {
        val startedAt = System.nanoTime()
        assertThrows<HttpTimeoutException> { send() }
        val elapsed = Duration.ofNanos(System.nanoTime() - startedAt)
        assertTrue(elapsed < Duration.ofSeconds(5), "took $elapsed")
    }

    @Test
    fun `discord gives up on a receiver that never answers`() =
        assertTimesOut { DiscordNotificationService(http, encryption).sendTest(NotificationContent.Discord(url, null)) }

    @Test
    fun `slack gives up on a receiver that never answers`() =
        assertTimesOut {
            SlackNotificationService(http, DisplayDateFormatter("UTC"), encryption).sendTest(NotificationContent.Slack(url, null))
        }

    @Test
    fun `teams gives up on a receiver that never answers`() =
        assertTimesOut {
            TeamsNotificationService(http, DisplayDateFormatter("UTC"), encryption).sendTest(NotificationContent.Teams(url, null))
        }

    @Test
    fun `mattermost gives up on a receiver that never answers`() =
        assertTimesOut {
            MattermostNotificationService(http, DisplayDateFormatter("UTC"), encryption, Clock.systemUTC(), Optional.empty())
                .sendTest(NotificationContent.Mattermost(url))
        }

    @Test
    fun `telegram gives up on a receiver that never answers`() =
        assertTimesOut {
            TelegramNotificationService(http, DisplayDateFormatter("UTC"), encryption, "http://127.0.0.1:${server.address.port}")
                .sendTest(NotificationContent.Telegram("1:token", "42"))
        }

    @Test
    fun `ntfy gives up on a receiver that never answers`() =
        assertTimesOut {
            NtfyNotificationService(http, DisplayDateFormatter("UTC"), encryption).sendTest(NotificationContent.Ntfy(url, "alerts"))
        }

    @Test
    fun `gotify gives up on a receiver that never answers`() =
        assertTimesOut {
            GotifyNotificationService(http, DisplayDateFormatter("UTC"), encryption).sendTest(NotificationContent.Gotify(url, "token"))
        }

    @Test
    fun `matrix gives up on a homeserver that never answers`() =
        assertTimesOut {
            MatrixNotificationService(http, DisplayDateFormatter("UTC"), encryption)
                .sendTest(NotificationContent.Matrix(url, "token", "!room:example.org"))
        }

    @Test
    fun `pagerduty gives up on a receiver that never answers`() =
        assertTimesOut {
            PagerDutyNotificationService(http, encryption, url).sendTest(NotificationContent.PagerDuty("key"))
        }

    @Test
    fun `pushover gives up on a receiver that never answers`() =
        assertTimesOut {
            PushoverNotificationService(http, encryption, url).sendTest(NotificationContent.Pushover("token", "user"))
        }

    @Test
    fun `web push gives up on a push service that never answers`() =
        assertTimesOut {
            val vapid =
                WebPushCrypto
                    .generateKeyPair()
            val browser =
                WebPushCrypto
                    .generateKeyPair()
            val p256dh =
                WebPushCrypto.base64Url(
                    WebPushCrypto
                        .rawPublicKey(browser.public as java.security.interfaces.ECPublicKey),
                )
            WebPushNotificationService(http, DisplayDateFormatter("UTC"), encryption, { vapid }, {}, "mailto:ops@example.com")
                .sendTest(
                    NotificationContent.WebPush(
                        listOf(
                            WebPushSubscription(url, p256dh, "AAAAAAAAAAAAAAAAAAAAAA"),
                        ),
                    ),
                )
        }

    @Test
    fun `generic webhook gives up on a receiver that never answers`() =
        assertTimesOut {
            WebhookNotificationService(http, DisplayDateFormatter("UTC"), encryption).sendTest(NotificationContent.Webhook(HttpMethod.POST, url))
        }

    @Test
    fun `the request builder carries the request timeout`() {
        val request = http.request(url).GET().build()
        assertEquals(Duration.ofMillis(300), request.timeout().get())
    }
}
