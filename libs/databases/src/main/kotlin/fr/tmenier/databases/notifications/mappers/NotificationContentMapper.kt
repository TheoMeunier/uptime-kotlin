package fr.tmenier.databases.notifications.mappers

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.platform.json.Json

object NotificationContentMapper {
    private val objectMapper = Json.mapper

    fun toDTO(
        notification: NotificationsChannelEntity,
        isPassword: Boolean = true,
    ): NotificationContent {
        val node = notification.content?.deepCopy<JsonNode>()
        if (notification.type == NotificationChannel.MAIL && isPassword) (node as ObjectNode).remove("password")
        val content = objectMapper.treeToValue(node, contentClass(notification.type))

        // The password is write-only for Jackson: take it straight from the stored JSON rather than relying on the conversion.
        if (!isPassword && content is NotificationContent.Mail) {
            return content.copy(password = node?.get("password")?.takeUnless { it.isNull }?.asText())
        }
        return content
    }

    fun withoutTokens(content: NotificationContent): NotificationContent =
        when (content) {
            is NotificationContent.Telegram -> content.copy(botToken = "")
            is NotificationContent.Ntfy -> content.copy(accessToken = null)
            is NotificationContent.Gotify -> content.copy(appToken = "")
            is NotificationContent.PagerDuty -> content.copy(routingKey = "")
            is NotificationContent.Matrix -> content.copy(accessToken = "")
            is NotificationContent.Pushover -> content.copy(appToken = "", userKey = "")
            is NotificationContent.WebPush -> content.copy(subscriptions = content.subscriptions.map { it.copy(auth = "") })
            is NotificationContent.Mail -> content.copy(security = content.resolvedSecurity())
            else -> content
        }

    fun withoutWebhookSecrets(content: NotificationContent): NotificationContent =
        when (val hidden = mapWebhookSecrets(content) { "" }) {
            is NotificationContent.Webhook -> hidden.copy(body = null)
            else -> hidden
        }

    fun mapWebhookSecrets(
        content: NotificationContent,
        transform: (String) -> String,
    ): NotificationContent =
        when (content) {
            is NotificationContent.Discord -> content.copy(webhookUrl = transform(content.webhookUrl))
            is NotificationContent.Slack -> content.copy(webhookUrl = transform(content.webhookUrl))
            is NotificationContent.Teams -> content.copy(webhookUrl = transform(content.webhookUrl))
            is NotificationContent.Mattermost -> content.copy(webhookUrl = transform(content.webhookUrl))
            is NotificationContent.Webhook ->
                content.copy(
                    url = transform(content.url),
                    headers = content.headers.mapValues { (_, value) -> transform(value) },
                )
            else -> content
        }

    private fun contentClass(type: NotificationChannel): Class<out NotificationContent> =
        when (type) {
            NotificationChannel.DISCORD -> NotificationContent.Discord::class.java
            NotificationChannel.TEAMS -> NotificationContent.Teams::class.java
            NotificationChannel.SLACK -> NotificationContent.Slack::class.java
            NotificationChannel.MAIL -> NotificationContent.Mail::class.java
            NotificationChannel.WEBHOOK -> NotificationContent.Webhook::class.java
            NotificationChannel.TELEGRAM -> NotificationContent.Telegram::class.java
            NotificationChannel.NTFY -> NotificationContent.Ntfy::class.java
            NotificationChannel.GOTIFY -> NotificationContent.Gotify::class.java
            NotificationChannel.WEB_PUSH -> NotificationContent.WebPush::class.java
            NotificationChannel.PAGERDUTY -> NotificationContent.PagerDuty::class.java
            NotificationChannel.MATRIX -> NotificationContent.Matrix::class.java
            NotificationChannel.PUSHOVER -> NotificationContent.Pushover::class.java
            NotificationChannel.MATTERMOST -> NotificationContent.Mattermost::class.java
        }

    fun toEntity(content: NotificationContent): Pair<JsonNode, NotificationChannel> {
        val type =
            when (content) {
                is NotificationContent.Discord -> NotificationChannel.DISCORD
                is NotificationContent.Teams -> NotificationChannel.TEAMS
                is NotificationContent.Slack -> NotificationChannel.SLACK
                is NotificationContent.Mail -> NotificationChannel.MAIL
                is NotificationContent.Webhook -> NotificationChannel.WEBHOOK
                is NotificationContent.Telegram -> NotificationChannel.TELEGRAM
                is NotificationContent.Ntfy -> NotificationChannel.NTFY
                is NotificationContent.Gotify -> NotificationChannel.GOTIFY
                is NotificationContent.WebPush -> NotificationChannel.WEB_PUSH
                is NotificationContent.PagerDuty -> NotificationChannel.PAGERDUTY
                is NotificationContent.Matrix -> NotificationChannel.MATRIX
                is NotificationContent.Pushover -> NotificationChannel.PUSHOVER
                is NotificationContent.Mattermost -> NotificationChannel.MATTERMOST
            }
        val jsonNode = objectMapper.valueToTree<JsonNode>(content)
        if (content is NotificationContent.Mail && content.password != null) {
            (jsonNode as ObjectNode).put("password", content.password)
        }

        return jsonNode to type
    }
}
