package fr.tmenier.core.notifications.channels.mattermost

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
import java.time.Clock
import java.time.Duration
import java.util.Optional

@ApplicationScoped
class MattermostNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
    private val clock: Clock,
    @param:ConfigProperty(name = "notifications.mattermost.icon-url")
    private val iconUrl: Optional<String>,
) : TypedNotificationInterfaces<NotificationContent.Mattermost> {
    override fun sendSuccess(
        content: NotificationContent.Mattermost,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val degraded = result.status == ProbeMonitorLogStatus.DEGRADED
        val title = "Service ${probe.name} is ${result.status}${OutageWindow.suffix(downtime)}"
        send(content, buildMessage(content, title, if (degraded) COLOR_DEGRADED else COLOR_SUCCESS, probe, result))
    }

    override fun sendFailure(
        content: NotificationContent.Mattermost,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        send(content, buildMessage(content, "Service ${probe.name} is ${result.status}", COLOR_FAILURE, probe, result))
    }

    override fun sendDegraded(
        content: NotificationContent.Mattermost,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        send(content, buildMessage(content, "Service ${probe.name} is ${result.status}", COLOR_DEGRADED, probe, result))
    }

    override fun sendReminder(
        content: NotificationContent.Mattermost,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val title = "Service ${probe.name} is still ${result.status} (reminder #$reminderIndex)"
        send(content, buildMessage(content, title, COLOR_REMINDER, probe, result))
    }

    override fun sendTest(content: NotificationContent.Mattermost) {
        val result = ProbeResult(ProbeMonitorLogStatus.SUCCESS, 0, TEST_MESSAGE, clock.instant())
        send(content, buildMessage(content, "Test notification", COLOR_TEST, probe = null, result = result))
    }

    override fun getNotificationType() = NotificationChannel.MATTERMOST.name

    internal fun buildMessage(
        content: NotificationContent.Mattermost,
        title: String,
        color: String,
        probe: ProbeDTO?,
        result: ProbeResult,
    ): String {
        val emoji =
            when (result.status) {
                ProbeMonitorLogStatus.SUCCESS -> ":white_check_mark:"
                ProbeMonitorLogStatus.FAILURE -> ":x:"
                ProbeMonitorLogStatus.DEGRADED -> ":warning:"
                else -> ":information_source:"
            }
        val message = result.message.take(MAX_MESSAGE_LENGTH).takeIf { it.isNotBlank() }
        val fallback = listOfNotNull(title, message).joinToString(": ")
        val link = probe?.url?.takeIf { it.startsWith("http://") || it.startsWith("https://") }

        return buildString {
            append("{")
            content.username?.takeIf { it.isNotBlank() }?.let { append("\"username\":\"${JsonText.escape(it)}\",") }
            content.channel?.takeIf { it.isNotBlank() }?.let { append("\"channel\":\"${JsonText.escape(it)}\",") }
            iconUrl.ifPresent { append("\"icon_url\":\"${JsonText.escape(it)}\",") }
            append("\"attachments\":[{")
            append("\"fallback\":\"${escape(fallback)}\"")
            append(",\"color\":\"$color\"")
            append(",\"title\":\"$emoji ${escape(title)}\"")
            link?.let { append(",\"title_link\":\"${JsonText.escape(it)}\"") }
            message?.let { append(",\"text\":\"${escape(it)}\"") }
            append(",\"fields\":[")
            append("{\"short\":true,\"title\":\"Status\",\"value\":\"${result.status}\"}")
            append(",{\"short\":true,\"title\":\"Date\",\"value\":\"${JsonText.escape(dates.format(result.runAt))}\"}")
            append("]}]}")
        }
    }

    private fun escape(text: String) = JsonText.escape(text.replace("@", "@$ZERO_WIDTH_SPACE"))

    private fun send(
        content: NotificationContent.Mattermost,
        json: String,
    ) {
        http.deliver("Mattermost", http.postJson(encryption.decryptIfEncrypted(content.webhookUrl), json), ::describe)
    }

    private fun describe(body: String): String = MESSAGE.find(body)?.groupValues?.get(1) ?: body.take(MAX_ERROR_LENGTH)

    private companion object {
        const val COLOR_SUCCESS = "#16A34A"
        const val COLOR_FAILURE = "#DC2626"
        const val COLOR_DEGRADED = "#D97706"
        const val COLOR_REMINDER = "#EA580C"
        const val COLOR_TEST = "#2563EB"
        const val TEST_MESSAGE = "This channel is set up correctly. Alerts and recoveries of your monitors will be posted here."
        const val ZERO_WIDTH_SPACE = "\u200B"
        const val MAX_MESSAGE_LENGTH = 4000
        const val MAX_ERROR_LENGTH = 200
        val MESSAGE = Regex("\"message\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
    }
}
