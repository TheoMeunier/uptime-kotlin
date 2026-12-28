package fr.tmenier.core.notifications.channels.pushover

import fr.tmenier.core.notifications.exceptions.NotificationRateLimitedException
import fr.tmenier.core.notifications.service.JsonText
import fr.tmenier.core.notifications.service.NotificationHttpClient
import fr.tmenier.core.notifications.service.OutageWindow
import fr.tmenier.core.notifications.service.TypedNotificationInterfaces
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.time.Duration

@ApplicationScoped
class PushoverNotificationService(
    private val http: NotificationHttpClient,
    private val encryption: EncryptionService,
    @param:ConfigProperty(name = "notifications.pushover.api-url", defaultValue = "https://api.pushover.net/1")
    private val apiUrl: String,
) : TypedNotificationInterfaces<NotificationContent.Pushover> {
    override fun sendSuccess(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        if (isEmergency(content)) cancelRepeats(content, probe)
        val title = "Service ${probe.name} is ${result.status}${OutageWindow.suffix(downtime)}"
        send(content, buildMessage(content, title, PRIORITY_NORMAL, probe, result))
    }

    override fun sendFailure(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildMessage(content, title, priorityOf(content), probe, result))
    }

    override fun sendDegraded(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        val title = "Service ${probe.name} is ${result.status}"
        send(content, buildMessage(content, title, PRIORITY_NORMAL, probe, result))
    }

    override fun sendReminder(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        if (isEmergency(content)) replacePreviousAlert(content, probe)
        val title = "Service ${probe.name} is still ${result.status} (reminder #$reminderIndex)"
        send(content, buildMessage(content, title, priorityOf(content), probe, result))
    }

    override fun sendTest(content: NotificationContent.Pushover) {
        send(content, buildMessage(content, "Uptime Kotlin", PRIORITY_NORMAL, probe = null, result = null))
    }

    override fun getNotificationType() = NotificationChannel.PUSHOVER.name

    internal fun tag(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
    ) = "uptime-kotlin-${probe.id}-${Integer.toHexString(userKey(content).hashCode())}"

    internal fun buildMessage(
        content: NotificationContent.Pushover,
        title: String,
        priority: Int,
        probe: ProbeDTO?,
        result: ProbeResult?,
    ): String {
        val message = result?.let { it.message.ifBlank { "Status: ${it.status}" } } ?: "Test notification"
        val url = probe?.url?.takeIf { it.startsWith("http") && it.length <= MAX_URL_LENGTH }

        return buildString {
            append("{")
            append("\"token\":\"${JsonText.escape(appToken(content))}\"")
            append(",\"user\":\"${JsonText.escape(userKey(content))}\"")
            append(",\"title\":\"${JsonText.escape(title.take(MAX_TITLE_LENGTH))}\"")
            append(",\"message\":\"${JsonText.escape(message.take(MAX_MESSAGE_LENGTH))}\"")
            append(",\"priority\":$priority")
            result?.let { append(",\"timestamp\":${it.runAt.epochSecond}") }
            url?.let { append(",\"url\":\"${JsonText.escape(it)}\"") }
            if (priority == PRIORITY_EMERGENCY && probe != null) {
                append(",\"retry\":${content.retrySeconds ?: DEFAULT_RETRY_SECONDS}")
                append(",\"expire\":${content.expireSeconds ?: DEFAULT_EXPIRE_SECONDS}")
                append(",\"tags\":\"${tag(content, probe)}\"")
            }
            append("}")
        }
    }

    private fun send(
        content: NotificationContent.Pushover,
        json: String,
    ) {
        http.deliver("Pushover", http.postJson("${baseUrl()}/messages.json", json)) { describe(it, content) }
    }

    private fun cancelRepeats(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
    ) {
        val url = "${baseUrl()}/receipts/cancel_by_tag/${tag(content, probe)}.json"
        val response = http.send(http.postJson(url, "{\"token\":\"${JsonText.escape(appToken(content))}\"}"))
        val status = response.statusCode()

        when {
            status in 200..299 -> {
                logger.info { "Pushover repeats cancelled for probe ${probe.id}" }
            }

            status == NotificationHttpClient.HTTP_TOO_MANY_REQUESTS -> {
                val retryAfter = NotificationHttpClient.retryAfter(response.headers().firstValue("Retry-After").orElse(null))
                throw NotificationRateLimitedException("Pushover returned HTTP 429 while cancelling the repeats", retryAfter)
            }

            status in 400..499 -> {
                logger.warn { "Pushover refused to cancel the repeats of probe ${probe.id}: HTTP $status: ${describe(response.body(), content)}" }
            }

            else -> {
                error("Pushover returned HTTP $status while cancelling the repeats: ${describe(response.body(), content)}")
            }
        }
    }

    private fun replacePreviousAlert(
        content: NotificationContent.Pushover,
        probe: ProbeDTO,
    ) {
        try {
            cancelRepeats(content, probe)
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            logger.warn(e) { "Previous Pushover alert of probe ${probe.id} not cancelled: ${e.message}" }
        }
    }

    private fun describe(
        body: String,
        content: NotificationContent.Pushover,
    ): String {
        val text = ERRORS.find(body)?.groupValues?.get(1) ?: body.take(MAX_ERROR_LENGTH)
        return listOf(appToken(content), userKey(content))
            .filter { it.isNotBlank() }
            .fold(text) { masked, secret -> masked.replace(secret, "***") }
    }

    private fun baseUrl() = apiUrl.trimEnd('/')

    private fun appToken(content: NotificationContent.Pushover) = encryption.decryptIfEncrypted(content.appToken)

    private fun userKey(content: NotificationContent.Pushover) = encryption.decryptIfEncrypted(content.userKey)

    private fun isEmergency(content: NotificationContent.Pushover) = priorityOf(content) == PRIORITY_EMERGENCY

    private fun priorityOf(content: NotificationContent.Pushover) =
        when (content.priority?.lowercase()) {
            "normal" -> PRIORITY_NORMAL
            "high" -> PRIORITY_HIGH
            else -> PRIORITY_EMERGENCY
        }

    private companion object {
        const val PRIORITY_NORMAL = 0
        const val PRIORITY_HIGH = 1
        const val PRIORITY_EMERGENCY = 2
        const val DEFAULT_RETRY_SECONDS = 60
        const val DEFAULT_EXPIRE_SECONDS = 3600
        const val MAX_TITLE_LENGTH = 250
        const val MAX_MESSAGE_LENGTH = 1024
        const val MAX_URL_LENGTH = 512
        const val MAX_ERROR_LENGTH = 200
        val ERRORS = Regex("\"errors\"\\s*:\\s*\\[\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
    }
}
