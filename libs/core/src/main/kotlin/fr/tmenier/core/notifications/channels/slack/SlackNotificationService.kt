package fr.tmenier.core.notifications.channels.slack

import fr.tmenier.core.notifications.service.JsonText
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.core.notifications.service.OutageWindow
import fr.tmenier.core.notifications.service.TypedNotificationInterfaces
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.time.DisplayDateFormatter
import jakarta.enterprise.context.ApplicationScoped
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class SlackNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
) : TypedNotificationInterfaces<NotificationContent.Slack> {
    override fun sendSuccess(
        content: NotificationContent.Slack,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val jsonPayload =
            buildSlackMessage(
                "Service ${probe.name} - ${result.status}${OutageWindow.suffix(downtime)}",
                result.message,
                if (result.status == ProbeMonitorLogStatus.DEGRADED) "#FFA500" else "#00FF00",
                result.runAt,
                result.status,
            )
        sendSlackNotification(content, jsonPayload)
    }

    override fun sendFailure(
        content: NotificationContent.Slack,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val jsonPayload =
            buildSlackMessage(
                "Service ${probe.name} - ${result.status}",
                result.message,
                "#FF0000",
                result.runAt,
                result.status,
            )
        sendSlackNotification(content, jsonPayload)
    }

    override fun sendDegraded(
        content: NotificationContent.Slack,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val jsonPayload =
            buildSlackMessage(
                "Service ${probe.name} - ${result.status}",
                result.message,
                "#FFA500",
                result.runAt,
                result.status,
            )
        sendSlackNotification(content, jsonPayload)
    }

    override fun sendReminder(
        content: NotificationContent.Slack,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val jsonPayload =
            buildSlackMessage(
                "Service ${probe.name} - still ${result.status} (reminder #$reminderIndex)",
                result.message,
                "#FF8C00",
                result.runAt,
                result.status,
            )
        sendSlackNotification(content, jsonPayload)
    }

    override fun sendTest(content: NotificationContent.Slack) {
        sendSlackNotification(
            content,
            buildSlackMessage(
                "Test notification",
                "Test notification",
                "#0078D4",
                Instant.now(),
                ProbeMonitorLogStatus.SUCCESS,
            ),
        )
    }

    override fun getNotificationType() = NotificationChannel.SLACK.name

    internal fun buildSlackMessage(
        title: String,
        message: String,
        color: String,
        runAt: Instant,
        status: ProbeMonitorLogStatus,
    ): String {
        val escapedTitle = JsonText.escape(title)
        val escapedMessage = JsonText.escape(message)
        val formattedDate = dates.format(runAt)
        val previewText = JsonText.escape(if (message.isBlank()) title else "$title: $message")

        val emoji =
            when (status) {
                ProbeMonitorLogStatus.SUCCESS -> ":white_check_mark:"
                ProbeMonitorLogStatus.FAILURE -> ":x:"
                ProbeMonitorLogStatus.DEGRADED -> ":warning:"
                else -> ":information_source:"
            }

        return """
            {
                "text": "$previewText",
                "attachments": [
                    {
                        "color": "$color",
                        "fallback": "$previewText",
                        "blocks": [
                            {
                                "type": "header",
                                "text": {
                                    "type": "plain_text",
                                    "text": "$emoji $escapedTitle",
                                    "emoji": true
                                }
                            },
                            {
                                "type": "section",
                                "text": {
                                    "type": "mrkdwn",
                                    "text": "$escapedMessage"
                                }
                            },
                            {
                                "type": "section",
                                "fields": [
                                    {
                                        "type": "mrkdwn",
                                        "text": "*Statut:*\n$status"
                                    },
                                    {
                                        "type": "mrkdwn",
                                        "text": "*Date:*\n$formattedDate"
                                    }
                                ]
                            }
                        ]
                    }
                ]
            }
            """.trimIndent()
    }

    private fun sendSlackNotification(
        content: NotificationContent.Slack,
        jsonPayload: String,
    ) = http.deliver("Slack", http.postJson(encryption.decryptIfEncrypted(content.webhookUrl), jsonPayload))
}
