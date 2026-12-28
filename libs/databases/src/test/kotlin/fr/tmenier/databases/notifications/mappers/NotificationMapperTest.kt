package fr.tmenier.databases.notifications.mappers

import com.fasterxml.jackson.databind.ObjectMapper
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.probes.model.HttpMethod
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class NotificationMapperTest {
    private fun mailEntity() =
        NotificationsChannelEntity().apply {
            id = UUID.randomUUID()
            name = "SMTP"
            type = NotificationChannel.MAIL
            content =
                ObjectMapper().readTree(
                    """
                    {"hostname":"smtp.example.com","port":587,"username":"user","password":"v2:encrypted",
                     "from":"from@example.com","to":"to@example.com"}
                    """,
                )
        }

    @Test
    fun `default dto hides the mail password`() {
        val content = NotificationMapper.toDto(mailEntity()).content as NotificationContent.Mail

        assertNull(content.password)
    }

    @Test
    fun `dto with secrets keeps the stored mail password`() {
        val content = NotificationMapper.toDto(mailEntity(), withSecrets = true).content as NotificationContent.Mail

        assertEquals("v2:encrypted", content.password)
    }

    @Test
    fun `hiding the password leaves the entity untouched`() {
        val entity = mailEntity()

        NotificationMapper.toDto(entity)

        assertEquals("v2:encrypted", entity.content?.get("password")?.asText())
        val content = NotificationMapper.toDto(entity, withSecrets = true).content as NotificationContent.Mail
        assertEquals("v2:encrypted", content.password)
    }

    @Test
    fun `stored mail content keeps the password`() {
        val (node, _) =
            NotificationContentMapper.toEntity(
                NotificationContent.Mail(
                    hostname = "smtp.example.com",
                    port = 587,
                    username = "user",
                    password = "v2:encrypted",
                    from = "from@example.com",
                    to = "to@example.com",
                ),
            )

        assertEquals("v2:encrypted", node.get("password")?.asText())
    }

    private fun channel(
        type: NotificationChannel,
        json: String,
    ) = NotificationsChannelEntity().apply {
        id = UUID.randomUUID()
        name = type.name
        this.type = type
        content = ObjectMapper().readTree(json)
        createdAt = Instant.now()
    }

    private val webhookChannels =
        listOf(
            channel(NotificationChannel.DISCORD, """{"webhookUrl":"https://discord.com/api/webhooks/1/secret","username":null}"""),
            channel(NotificationChannel.SLACK, """{"webhookUrl":"https://hooks.slack.com/services/T/B/secret","username":null}"""),
            channel(NotificationChannel.TEAMS, """{"webhookUrl":"https://example.webhook.office.com/secret","username":null}"""),
            channel(NotificationChannel.WEBHOOK, """{"method":"POST","url":"https://example.com/hook?token=secret"}"""),
            channel(NotificationChannel.MATTERMOST, """{"webhookUrl":"https://chat.example.com/hooks/secret"}"""),
        )

    @Test
    fun `show dto hides webhook urls by default`() {
        webhookChannels.forEach { entity ->
            val content = NotificationMapper.toShowDto(entity).content

            val url =
                when (content) {
                    is NotificationContent.Discord -> content.webhookUrl
                    is NotificationContent.Slack -> content.webhookUrl
                    is NotificationContent.Teams -> content.webhookUrl
                    is NotificationContent.Mattermost -> content.webhookUrl
                    is NotificationContent.Webhook -> content.url
                    else -> error("Unexpected content $content")
                }
            assertEquals("", url, "${entity.type} leaks its webhook URL")
        }
    }

    @Test
    fun `show dto reveals webhook urls when asked`() {
        val discord = NotificationMapper.toShowDto(webhookChannels[0], revealWebhookUrls = true).content as NotificationContent.Discord
        val webhook = NotificationMapper.toShowDto(webhookChannels[3], revealWebhookUrls = true).content as NotificationContent.Webhook

        assertEquals("https://discord.com/api/webhooks/1/secret", discord.webhookUrl)
        assertEquals("https://example.com/hook?token=secret", webhook.url)
    }

    @Test
    fun `show dto decrypts webhook urls for the admin`() {
        val encrypted =
            channel(NotificationChannel.SLACK, """{"webhookUrl":"enc:v2:hooks.slack.com/services/T/B/secret","username":null}""")

        val content =
            NotificationMapper
                .toShowDto(encrypted, revealWebhookUrls = true) { "https://" + it.removePrefix("enc:v2:") }
                .content as NotificationContent.Slack

        assertEquals("https://hooks.slack.com/services/T/B/secret", content.webhookUrl)
    }

    @Test
    fun `show dto never decrypts webhook urls it hides`() {
        webhookChannels.forEach { entity ->
            NotificationMapper.toShowDto(entity) { error("must not decrypt a hidden URL, got $it") }
        }
    }

    @Test
    fun `mapWebhookSecrets only touches the url and the header values of webhook channels`() {
        val webhook = NotificationContent.Webhook(HttpMethod.POST, "https://example.com/hook", mapOf("X-Api-Key" to "secret"), "{}")
        val telegram = NotificationContent.Telegram("enc:v2:token", "42")

        assertEquals(webhook.copy(url = "X", headers = mapOf("X-Api-Key" to "X")), NotificationContentMapper.mapWebhookSecrets(webhook) { "X" })
        assertEquals(telegram, NotificationContentMapper.mapWebhookSecrets(telegram) { "X" })
    }

    private val customWebhook =
        channel(
            NotificationChannel.WEBHOOK,
            """{"method":"POST","url":"https://example.com/hook","headers":{"X-Api-Key":"secret"},"body":"token=secret"}""",
        )

    @Test
    fun `show dto hides the header values and the body of a webhook by default`() {
        val content = NotificationMapper.toShowDto(customWebhook).content as NotificationContent.Webhook

        assertEquals(mapOf("X-Api-Key" to ""), content.headers)
        assertNull(content.body)
    }

    @Test
    fun `show dto reveals the headers and the body of a webhook to the admin`() {
        val content = NotificationMapper.toShowDto(customWebhook, revealWebhookUrls = true).content as NotificationContent.Webhook

        assertEquals(mapOf("X-Api-Key" to "secret"), content.headers)
        assertEquals("token=secret", content.body)
    }

    @Test
    fun `a webhook without headers nor body is stored as before`() {
        val (node, _) = NotificationContentMapper.toEntity(NotificationContent.Webhook(HttpMethod.POST, "https://example.com/hook"))

        assertEquals(setOf("method", "url"), node.fieldNames().asSequence().toSet())
    }
}
