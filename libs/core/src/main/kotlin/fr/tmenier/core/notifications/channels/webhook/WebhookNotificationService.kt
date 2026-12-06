package fr.tmenier.core.notifications.channels.webhook

import fr.tmenier.core.notifications.service.JsonText
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.core.notifications.service.TypedNotificationInterfaces
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import jakarta.enterprise.context.ApplicationScoped
import java.net.http.HttpRequest
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class WebhookNotificationService(
    private val http: NotificationHttpClient,
    private val encryption: EncryptionService,
) : TypedNotificationInterfaces<NotificationContent.Webhook> {
    override fun sendSuccess(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val payload =
            buildPayload(
                name = probe.name,
                message = result.message,
                runAt = result.runAt,
                status = result.status,
                event = NotificationEvent.RECOVERY,
                downtime = downtime,
            )
        sendWebhook(content, payload)
    }

    override fun sendFailure(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val payload = buildPayload(probe.name, result.message, result.runAt, result.status, NotificationEvent.FAILURE)
        sendWebhook(content, payload)
    }

    override fun sendDegraded(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val payload =
            buildPayload(
                name = probe.name,
                message = result.message,
                runAt = result.runAt,
                status = result.status,
                event = NotificationEvent.DEGRADED,
            )
        sendWebhook(content, payload)
    }

    override fun sendReminder(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val payload =
            buildPayload(
                name = probe.name,
                message = result.message,
                runAt = result.runAt,
                status = result.status,
                event = NotificationEvent.REMINDER,
                reminderIndex = reminderIndex,
            )
        sendWebhook(content, payload)
    }

    override fun sendTest(content: NotificationContent.Webhook) {
        sendWebhook(
            content,
            buildPayload(
                "Test",
                "Test notification",
                Instant.now(),
                ProbeMonitorLogStatus.SUCCESS,
                NotificationEvent.NONE,
            ),
        )
    }

    override fun getNotificationType() = NotificationChannel.WEBHOOK.name

    private fun buildPayload(
        name: String,
        message: String,
        runAt: Instant,
        status: ProbeMonitorLogStatus,
        event: NotificationEvent,
        reminderIndex: Int = 0,
        downtime: Duration? = null,
    ): String {
        val escapedName = JsonText.escape(name)
        val escapedMessage = JsonText.escape(message)

        return """
            {
                "name": "$escapedName",
                "status": "${status.name}",
                "event": "${event.name}",
                "reminderIndex": $reminderIndex,
                "downtimeSeconds": ${downtime?.seconds ?: "null"},
                "message": "$escapedMessage",
                "runAt": "$runAt"
            }
            """.trimIndent()
    }

    private fun sendWebhook(
        content: NotificationContent.Webhook,
        jsonPayload: String,
    ) {
        val body =
            when (content.method) {
                HttpMethod.GET -> HttpRequest.BodyPublishers.noBody()
                else -> HttpRequest.BodyPublishers.ofString(jsonPayload)
            }
        http.deliver("Webhook", http.request(encryption.decryptIfEncrypted(content.url)).method(content.method.name, body).build())
    }
}
