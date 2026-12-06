package fr.tmenier.core.notifications.channels.teams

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
class TeamsNotificationService(
    private val http: NotificationHttpClient,
    private val dates: DisplayDateFormatter,
    private val encryption: EncryptionService,
) : TypedNotificationInterfaces<NotificationContent.Teams> {
    override fun sendSuccess(
        content: NotificationContent.Teams,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        val jsonPayload =
            buildTeamsMessage(
                "Service ${probe.name} - ${result.status}${OutageWindow.suffix(downtime)}",
                result.message,
                if (result.status == ProbeMonitorLogStatus.DEGRADED) "FFA500" else "00FF00",
                result.runAt,
                result.status,
            )
        sendTeamsNotification(content, jsonPayload)
    }

    override fun sendFailure(
        content: NotificationContent.Teams,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val jsonPayload =
            buildTeamsMessage(
                "Service ${probe.name} - ${result.status}",
                result.message,
                "FF0000",
                result.runAt,
                result.status,
            )
        sendTeamsNotification(content, jsonPayload)
    }

    override fun sendDegraded(
        content: NotificationContent.Teams,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val jsonPayload =
            buildTeamsMessage(
                "Service ${probe.name} - ${result.status}",
                result.message,
                "FFA500",
                result.runAt,
                result.status,
            )
        sendTeamsNotification(content, jsonPayload)
    }

    override fun sendReminder(
        content: NotificationContent.Teams,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        val jsonPayload =
            buildTeamsMessage(
                "Service ${probe.name} - still ${result.status} (reminder #$reminderIndex)",
                result.message,
                "FF8C00",
                result.runAt,
                result.status,
            )
        sendTeamsNotification(content, jsonPayload)
    }

    override fun sendTest(content: NotificationContent.Teams) {
        sendTeamsNotification(
            content,
            buildTeamsMessage(
                "Test notification",
                "Test notification",
                "0078D4",
                Instant.now(),
                ProbeMonitorLogStatus.SUCCESS,
            ),
        )
    }

    override fun getNotificationType() = NotificationChannel.TEAMS.name

    private fun buildTeamsMessage(
        title: String,
        message: String,
        themeColor: String,
        runAt: Instant,
        status: ProbeMonitorLogStatus,
    ): String {
        val escapedTitle = JsonText.escape(title)
        val escapedMessage = JsonText.escape(message)
        val formattedDate = dates.format(runAt)

        return """
            {
                "@type": "MessageCard",
                "@context": "https://schema.org/extensions",
                "themeColor": "$themeColor",
                "title": "$escapedTitle",
                "text": "$escapedMessage",
                "sections": [
                    {
                        "facts": [
                            {
                                "name": "Statut:",
                                "value": "$status"
                            },
                            {
                                "name": "Date:",
                                "value": "$formattedDate"
                            }
                        ]
                    }
                ]
            }
            """.trimIndent()
    }

    private fun sendTeamsNotification(
        content: NotificationContent.Teams,
        jsonPayload: String,
    ) = http.deliver("Teams", http.postJson(encryption.decryptIfEncrypted(content.webhookUrl), jsonPayload))
}
