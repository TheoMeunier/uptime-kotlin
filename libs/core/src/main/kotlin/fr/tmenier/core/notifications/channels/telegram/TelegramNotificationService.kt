package fr.tmenier.core.notifications.channels.telegram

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
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class TelegramNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
    @param:ConfigProperty(name = "notifications.telegram.api-url", defaultValue = "https://api.telegram.org")
    apiUrl: String,
) : TypedNotificationInterfaces<NotificationContent.Telegram> {
    private val apiUrl = apiUrl.trimEnd('/')

    override fun sendSuccess(
        content: NotificationContent.Telegram,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val title = "Service ${probe.name} is ${result.status}${OutageWindow.suffix(downtime)}"
        send(content, buildMessage(if (result.status == ProbeMonitorLogStatus.DEGRADED) "🟡" else "✅", title, result.message, result.status, result.runAt))
    }

    override fun sendFailure(
        content: NotificationContent.Telegram,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildMessage("🔴", title, result.message, result.status, result.runAt))
    }

    override fun sendDegraded(
        content: NotificationContent.Telegram,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildMessage("🟡", title, result.message, result.status, result.runAt))
    }

    override fun sendReminder(
        content: NotificationContent.Telegram,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val title = "Service ${probe.name} is still ${result.status} (reminder #$reminderIndex)"
        send(content, buildMessage("🟠", title, result.message, result.status, result.runAt))
    }

    override fun sendTest(content: NotificationContent.Telegram) {
        send(content, buildMessage("🔵", "Test notification", "Test notification", ProbeMonitorLogStatus.SUCCESS, Instant.now()))
    }

    override fun getNotificationType() = NotificationChannel.TELEGRAM.name

    internal fun buildMessage(
        emoji: String,
        title: String,
        message: String,
        status: ProbeMonitorLogStatus,
        runAt: Instant,
    ): String =
        buildString {
            append("$emoji <b>${escapeHtml(title)}</b>")
            if (message.isNotBlank()) append("\n\n${escapeHtml(message.take(MAX_DETAIL_LENGTH))}")
            append("\n\n<b>Status:</b> $status")
            append("\n<b>Date:</b> ${escapeHtml(dates.format(runAt))}")
        }

    internal fun buildPayload(
        content: NotificationContent.Telegram,
        text: String,
    ): String =
        buildString {
            append("{")
            append("\"chat_id\":\"${JsonText.escape(content.chatId)}\"")
            content.messageThreadId?.let { append(",\"message_thread_id\":$it") }
            append(",\"text\":\"${JsonText.escape(text)}\"")
            append(",\"parse_mode\":\"HTML\"")
            append(",\"disable_web_page_preview\":true")
            append("}")
        }

    private fun send(
        content: NotificationContent.Telegram,
        text: String,
    ) {
        val botToken = encryption.decryptIfEncrypted(content.botToken)
        val request = http.postJson("$apiUrl/bot$botToken/sendMessage", buildPayload(content, text))
        http.deliver("Telegram", request, ::describe)
    }

    private fun describe(body: String): String = DESCRIPTION.find(body)?.groupValues?.get(1) ?: body.take(200)

    private fun escapeHtml(text: String): String =
        text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

    companion object {
        private const val MAX_DETAIL_LENGTH = 3000
        private val DESCRIPTION = Regex("\"description\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
    }
}
