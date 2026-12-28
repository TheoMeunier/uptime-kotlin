package fr.tmenier.api.notifications.services

import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelDiscordRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelGotifyRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelMailRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelMatrixRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelMattermostRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelNtfyRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelPagerDutyRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelPushoverRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelSlackRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelTeamsRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelTelegramRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelWebPushRequest
import fr.tmenier.api.notifications.requests.ValidNotificationChannelWebhookRequest
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.dtos.NotificationDto
import fr.tmenier.databases.notifications.dtos.WebPushSubscription
import fr.tmenier.databases.probes.model.SmtpSecurity
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ResolveNotificationContentService(
    private val encryptionService: EncryptionService,
) {
    fun resolveForTesting(
        request: BaseSaveNotificationRequest,
        existingNotification: NotificationDto? = null,
    ): NotificationContent = resolve(request, isUpdate = existingNotification != null, existingNotification, isTesting = true)

    fun resolve(
        request: BaseSaveNotificationRequest,
        isUpdate: Boolean,
        existingNotification: NotificationDto?,
        isTesting: Boolean = false,
    ): NotificationContent =
        when (request) {
            is ValidNotificationChannelDiscordRequest ->
                NotificationContent.Discord(
                    webhookUrl = request.webhookUrl,
                    username = request.username,
                )

            is ValidNotificationChannelSlackRequest ->
                NotificationContent.Slack(
                    webhookUrl = request.webhookUrl,
                    username = request.username,
                )

            is ValidNotificationChannelTeamsRequest ->
                NotificationContent.Teams(
                    webhookUrl = request.webhookUrl,
                    username = request.username,
                )

            is ValidNotificationChannelMattermostRequest ->
                NotificationContent.Mattermost(
                    webhookUrl = request.webhookUrl.trim(),
                    username = request.username?.trim()?.ifBlank { null },
                    channel = request.channel?.trim()?.ifBlank { null },
                )

            is ValidNotificationChannelWebhookRequest ->
                NotificationContent.Webhook(
                    url = request.url,
                    method = request.method,
                    headers = request.headers.orEmpty().mapValues { (_, value) -> encryptHeader(value) },
                    body = request.body?.ifBlank { null },
                )

            is ValidNotificationChannelTelegramRequest ->
                NotificationContent.Telegram(
                    botToken =
                        requireNotNull(resolveToken(request.botToken, existingContent<NotificationContent.Telegram>(existingNotification)?.botToken)) {
                            "Bot token is required"
                        },
                    chatId = request.chatId.trim(),
                    messageThreadId = request.messageThreadId,
                )

            is ValidNotificationChannelNtfyRequest ->
                NotificationContent.Ntfy(
                    serverUrl = request.serverUrl.trim(),
                    topic = request.topic.trim(),
                    accessToken =
                        if (request.removeAccessToken == true) {
                            null
                        } else {
                            resolveToken(request.accessToken, existingContent<NotificationContent.Ntfy>(existingNotification)?.accessToken)
                        },
                )

            is ValidNotificationChannelGotifyRequest ->
                NotificationContent.Gotify(
                    serverUrl = request.serverUrl.trim(),
                    appToken =
                        requireNotNull(resolveToken(request.appToken, existingContent<NotificationContent.Gotify>(existingNotification)?.appToken)) {
                            "Application token is required"
                        },
                )

            is ValidNotificationChannelPagerDutyRequest ->
                NotificationContent.PagerDuty(
                    routingKey =
                        requireNotNull(resolveToken(request.routingKey, existingContent<NotificationContent.PagerDuty>(existingNotification)?.routingKey)) {
                            "Integration key is required"
                        },
                    severity =
                        request.severity
                            ?.trim()
                            ?.lowercase()
                            ?.ifBlank { null },
                )

            is ValidNotificationChannelMatrixRequest ->
                NotificationContent.Matrix(
                    homeserverUrl = request.homeserverUrl.trim(),
                    accessToken =
                        requireNotNull(resolveToken(request.accessToken, existingContent<NotificationContent.Matrix>(existingNotification)?.accessToken)) {
                            "Access token is required"
                        },
                    roomId = request.roomId.trim(),
                )

            is ValidNotificationChannelPushoverRequest -> {
                val stored = existingContent<NotificationContent.Pushover>(existingNotification)
                NotificationContent.Pushover(
                    appToken = requireNotNull(resolveToken(request.appToken, stored?.appToken)) { "Application token is required" },
                    userKey = requireNotNull(resolveToken(request.userKey, stored?.userKey)) { "User key is required" },
                    priority = request.priority?.ifBlank { null },
                    retrySeconds = request.retrySeconds,
                    expireSeconds = request.expireSeconds,
                )
            }

            is ValidNotificationChannelWebPushRequest -> resolveWebPush(request, existingContent(existingNotification), isTesting)

            is ValidNotificationChannelMailRequest -> {
                val security = request.security ?: if (request.starttls == true) SmtpSecurity.STARTTLS else SmtpSecurity.IGNORE_TLS
                val username = request.username?.ifBlank { null }
                NotificationContent.Mail(
                    hostname = request.hostname,
                    port = request.port,
                    starttls = security == SmtpSecurity.STARTTLS,
                    security = security,
                    username = username,
                    password =
                        if (username == null) {
                            null
                        } else if (isTesting) {
                            request.password?.ifBlank { null }
                                ?: existingContent<NotificationContent.Mail>(existingNotification)?.password
                                ?: throw IllegalArgumentException("Password is required for testing")
                        } else {
                            resolvePassword(request.password?.ifBlank { null }, isUpdate, existingNotification)
                        },
                    from = request.from,
                    to = request.to,
                )
            }

            else -> throw IllegalArgumentException("Invalid notification channel type: ${request.notificationType}")
        }

    private fun encryptHeader(value: String): String =
        requireNotNull(runCatching { encryptionService.ensureEncrypted(value) }.getOrNull()) {
            "A header was encrypted with an unknown key, type it again"
        }

    private fun resolveToken(
        incoming: String?,
        stored: String?,
    ): String? {
        incoming?.trim()?.ifBlank { null }?.let { return encryptionService.encrypt(it) }
        return stored?.let {
            if (encryptionService.isEncryptedWithCurrentKey(it)) it else encryptionService.encrypt(encryptionService.decryptIfEncrypted(it))
        }
    }

    private fun resolveWebPush(
        request: ValidNotificationChannelWebPushRequest,
        stored: NotificationContent.WebPush?,
        isTesting: Boolean,
    ): NotificationContent.WebPush {
        val storedByEndpoint = stored?.subscriptions.orEmpty().associateBy { it.endpoint }

        val subscriptions =
            request.subscriptions
                .orEmpty()
                .distinctBy { it.endpoint.trim() }
                .mapNotNull { incoming ->
                    val endpoint = incoming.endpoint.trim()
                    val label = incoming.label?.trim()?.ifBlank { null }
                    val auth = incoming.auth?.trim()?.ifBlank { null }
                    val previous = storedByEndpoint[endpoint]

                    when {
                        // A browser already stored, sent back without its secret (the API never returns it): keep its keys.
                        auth == null && previous != null -> {
                            previous.copy(
                                auth = requireNotNull(resolveToken(null, previous.auth)),
                                label = label ?: previous.label,
                            )
                        }

                        // A test only reaches the browsers whose keys are in the form (the channel is not saved yet).
                        auth == null && isTesting -> {
                            null
                        }

                        else -> {
                            WebPushSubscription(
                                endpoint = endpoint,
                                p256dh = requireNotNull(incoming.p256dh?.trim()?.ifBlank { null }) { "The subscription key (p256dh) is missing" },
                                auth = encryptionService.encrypt(requireNotNull(auth) { "The subscription secret (auth) is missing" }),
                                label = label,
                            )
                        }
                    }
                }

        require(subscriptions.isNotEmpty()) {
            if (isTesting) "Add this browser to the channel to send it a test" else "Add at least one browser"
        }
        return NotificationContent.WebPush(subscriptions)
    }

    private inline fun <reified T : NotificationContent> existingContent(existing: NotificationDto?): T? = existing?.content as? T

    private fun resolvePassword(
        incomingPassword: String?,
        isUpdate: Boolean,
        existingNotification: NotificationDto?,
    ): String {
        if (!isUpdate) {
            requireNotNull(incomingPassword) { "Password is required on creation" }
            return encryptionService.encrypt(incomingPassword)
        }

        return if (incomingPassword != null) {
            encryptionService.encrypt(incomingPassword)
        } else {
            val content =
                requireNotNull(existingNotification) {
                    "Existing notification not found for update"
                }.content

            (content as? NotificationContent.Mail)?.password
                ?: throw BadRequestException("Password is required")
        }
    }
}
