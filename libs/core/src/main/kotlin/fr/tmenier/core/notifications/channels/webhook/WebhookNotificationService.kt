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
import fr.tmenier.platform.time.DisplayDateFormatter
import fr.tmenier.platform.time.toHumanReadable
import jakarta.enterprise.context.ApplicationScoped
import java.net.http.HttpRequest
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class WebhookNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
) : TypedNotificationInterfaces<NotificationContent.Webhook> {
    override fun sendSuccess(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) = sendWebhook(content, alert(probe, result, NotificationEvent.RECOVERY, downtime = downtime))

    override fun sendFailure(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
    ) = sendWebhook(content, alert(probe, result, NotificationEvent.FAILURE))

    override fun sendDegraded(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
    ) = sendWebhook(content, alert(probe, result, NotificationEvent.DEGRADED))

    override fun sendReminder(
        content: NotificationContent.Webhook,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) = sendWebhook(content, alert(probe, result, NotificationEvent.REMINDER, reminderIndex = reminderIndex))

    override fun sendTest(content: NotificationContent.Webhook) {
        sendWebhook(
            content,
            WebhookAlert(
                name = "Test",
                url = "https://example.com",
                message = "Test notification",
                runAt = Instant.now(),
                status = ProbeMonitorLogStatus.SUCCESS,
                event = NotificationEvent.NONE,
            ),
        )
    }

    override fun getNotificationType() = NotificationChannel.WEBHOOK.name

    private data class WebhookAlert(
        val name: String,
        val url: String,
        val message: String,
        val runAt: Instant,
        val status: ProbeMonitorLogStatus,
        val event: NotificationEvent,
        val reminderIndex: Int = 0,
        val downtime: Duration? = null,
    ) {
        val isRecovery: Boolean get() = event == NotificationEvent.RECOVERY || event == NotificationEvent.NONE
    }

    private fun alert(
        probe: ProbeDTO,
        result: ProbeResult,
        event: NotificationEvent,
        reminderIndex: Int = 0,
        downtime: Duration? = null,
    ) = WebhookAlert(
        name = probe.name,
        url = probe.url.orEmpty(),
        message = result.message,
        runAt = result.runAt,
        status = result.status,
        event = event,
        reminderIndex = reminderIndex,
        downtime = downtime,
    )

    private fun variables(alert: WebhookAlert): Map<String, String> =
        mapOf(
            "name" to alert.name,
            "url" to alert.url,
            "status" to alert.status.name,
            "event" to alert.event.name,
            "message" to alert.message,
            "date" to dates.format(alert.runAt),
            "runAt" to alert.runAt.toString(),
            "downtime" to
                alert.downtime
                    ?.toHumanReadable()
                    .orEmpty(),
            "downtimeSeconds" to (alert.downtime?.seconds ?: 0).toString(),
            "reminderIndex" to alert.reminderIndex.toString(),
        )

    private fun defaultPayload(alert: WebhookAlert): String =
        """
        {
            "name": "${JsonText.escape(alert.name)}",
            "status": "${alert.status.name}",
            "event": "${alert.event.name}",
            "reminderIndex": ${alert.reminderIndex},
            "downtimeSeconds": ${alert.downtime?.seconds ?: "null"},
            "message": "${JsonText.escape(alert.message)}",
            "runAt": "${alert.runAt}"
        }
        """.trimIndent()

    private fun sendWebhook(
        content: NotificationContent.Webhook,
        alert: WebhookAlert,
    ) {
        val variables = variables(alert)

        fun render(
            template: String,
            escaping: WebhookTemplate.Escaping,
        ) = WebhookTemplate.render(template, variables, alert.isRecovery, escaping)

        val headers =
            content.headers.mapValues { (_, value) -> render(encryption.decryptIfEncrypted(value), WebhookTemplate.Escaping.HEADER) }
        val contentType = headers.entries.firstOrNull { it.key.equals("Content-Type", ignoreCase = true) }?.value ?: "application/json"
        val customBody = content.body?.ifBlank { null }

        val body =
            when {
                customBody != null -> render(customBody, WebhookTemplate.bodyEscaping(contentType))
                content.method == HttpMethod.GET -> null
                else -> defaultPayload(alert)
            }

        val request =
            http
                .request(render(encryption.decryptIfEncrypted(content.url), WebhookTemplate.Escaping.URL))
                .method(content.method.name, body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
        headers.forEach { (name, value) -> request.setHeader(name, value) }

        http.deliver("Webhook", request.build())
    }
}
