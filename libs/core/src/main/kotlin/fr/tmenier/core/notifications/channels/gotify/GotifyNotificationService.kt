package fr.tmenier.core.notifications.channels.gotify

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
class GotifyNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
) : TypedNotificationInterfaces<NotificationContent.Gotify> {
    override fun sendSuccess(
        content: NotificationContent.Gotify,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val title = "Service ${probe.name} is ${result.status}${OutageWindow.suffix(downtime)}"
        send(content, buildPayload(title, result, PRIORITY_DEFAULT))
    }

    override fun sendFailure(
        content: NotificationContent.Gotify,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildPayload(title, result, PRIORITY_HIGH))
    }

    override fun sendDegraded(
        content: NotificationContent.Gotify,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildPayload(title, result, PRIORITY_DEFAULT))
    }

    override fun sendReminder(
        content: NotificationContent.Gotify,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val title = "Service ${probe.name} is still ${result.status} (reminder #$reminderIndex)"
        send(content, buildPayload(title, result, PRIORITY_HIGH))
    }

    override fun sendTest(content: NotificationContent.Gotify) {
        val result = ProbeResult(ProbeMonitorLogStatus.SUCCESS, 0, "Test notification", Instant.now())
        send(content, buildPayload("Test notification", result, PRIORITY_DEFAULT))
    }

    override fun getNotificationType() = NotificationChannel.GOTIFY.name

    internal fun buildPayload(
        title: String,
        result: ProbeResult,
        priority: Int,
    ): String {
        val message =
            listOf(result.message, "Status: ${result.status}", "Date: ${dates.format(result.runAt)}")
                .filter { it.isNotBlank() }
                .joinToString("\n")

        return buildString {
            append("{")
            append("\"title\":\"${JsonText.escape(title)}\"")
            append(",\"message\":\"${JsonText.escape(message.take(MAX_MESSAGE_LENGTH))}\"")
            append(",\"priority\":$priority")
            append(",\"extras\":{\"client::display\":{\"contentType\":\"text/plain\"}}")
            append("}")
        }
    }

    private fun send(
        content: NotificationContent.Gotify,
        json: String,
    ) {
        val headers = mapOf("X-Gotify-Key" to encryption.decryptIfEncrypted(content.appToken))
        http.deliver("Gotify", http.postJson(content.serverUrl.trimEnd('/') + "/message", json, headers), ::describe)
    }

    private fun describe(body: String): String = ERROR.find(body)?.groupValues?.get(1) ?: body.take(200)

    private companion object {
        const val MAX_MESSAGE_LENGTH = 3500
        const val PRIORITY_DEFAULT = 5
        const val PRIORITY_HIGH = 8
        val ERROR = Regex("\"errorDescription\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
    }
}
