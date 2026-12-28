package fr.tmenier.api.notifications.requests

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import fr.tmenier.core.notifications.channels.webhook.WebhookHeaders
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.SmtpSecurity
import fr.tmenier.platform.validation.EmailList
import fr.tmenier.platform.validation.HostnameOrIp
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.Valid
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import jakarta.validation.groups.Default
import org.hibernate.validator.constraints.URL
import java.util.UUID

interface OnCreate : Default

interface OnUpdate : Default

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "notification_type", visible = true)
@JsonSubTypes(
    JsonSubTypes.Type(value = ValidNotificationChannelDiscordRequest::class, name = "DISCORD"),
    JsonSubTypes.Type(value = ValidNotificationChannelTeamsRequest::class, name = "TEAMS"),
    JsonSubTypes.Type(value = ValidNotificationChannelMailRequest::class, name = "MAIL"),
    JsonSubTypes.Type(value = ValidNotificationChannelSlackRequest::class, name = "SLACK"),
    JsonSubTypes.Type(value = ValidNotificationChannelWebhookRequest::class, name = "WEBHOOK"),
    JsonSubTypes.Type(value = ValidNotificationChannelTelegramRequest::class, name = "TELEGRAM"),
    JsonSubTypes.Type(value = ValidNotificationChannelNtfyRequest::class, name = "NTFY"),
    JsonSubTypes.Type(value = ValidNotificationChannelGotifyRequest::class, name = "GOTIFY"),
    JsonSubTypes.Type(value = ValidNotificationChannelWebPushRequest::class, name = "WEB_PUSH"),
    JsonSubTypes.Type(value = ValidNotificationChannelPagerDutyRequest::class, name = "PAGERDUTY"),
    JsonSubTypes.Type(value = ValidNotificationChannelMatrixRequest::class, name = "MATRIX"),
    JsonSubTypes.Type(value = ValidNotificationChannelPushoverRequest::class, name = "PUSHOVER"),
    JsonSubTypes.Type(value = ValidNotificationChannelMattermostRequest::class, name = "MATTERMOST"),
)
@RegisterForReflection
abstract class BaseSaveNotificationRequest {
    @field:NotBlank(message = "Name is required")
    lateinit var name: String

    @field:NotNull(message = "Type notification channel is required")
    lateinit var notificationType: NotificationChannel

    @field:NotNull(message = "Is default is required")
    var isDefault: Boolean? = false

    var tagIds: List<UUID>? = null
}

@RegisterForReflection
data class ValidNotificationChannelDiscordRequest(
    @field:URL(message = "Invalid URL format")
    val webhookUrl: String,
    var username: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelTeamsRequest(
    @field:URL(message = "Invalid URL format")
    val webhookUrl: String,
    var username: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelWebhookRequest(
    @field:URL(message = "Invalid URL format")
    val url: String,
    val method: HttpMethod,
    val headers: Map<String, String>? = null,
    @field:Size(max = 20_000, message = "Body must be at most 20000 characters")
    val body: String? = null,
) : BaseSaveNotificationRequest() {
    @AssertTrue(message = "Invalid header: check the names (Host and Content-Length are not allowed) and use plain ASCII values")
    @JsonIgnore
    fun isHeadersValid(): Boolean = WebhookHeaders.isValid(headers.orEmpty())
}

@RegisterForReflection
data class ValidNotificationChannelSlackRequest(
    @field:URL(message = "Invalid URL format")
    val webhookUrl: String,
    var username: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelMattermostRequest(
    @field:NotBlank(message = "Webhook URL is required")
    @field:URL(message = "Invalid URL format")
    val webhookUrl: String,
    @field:Size(max = 255, message = "Bot name is too long")
    val username: String? = null,
    @field:Pattern(regexp = "^\\s*([@#]?[A-Za-z0-9._-]{1,64})?\\s*$", message = "Invalid channel: use its name in the URL, or @username")
    val channel: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelTelegramRequest(
    @field:NotBlank(message = "Bot token is required", groups = [OnCreate::class])
    @field:Pattern(regexp = "^(\\d+:[A-Za-z0-9_-]+)?$", message = "Invalid bot token format")
    val botToken: String? = null,
    @field:NotBlank(message = "Chat id is required")
    @field:Pattern(regexp = "^(-?\\d+|@[A-Za-z][A-Za-z0-9_]{3,})$", message = "Invalid chat id")
    val chatId: String,
    @field:Min(1)
    val messageThreadId: Long? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelNtfyRequest(
    @field:NotBlank(message = "Server URL is required")
    @field:URL(message = "Invalid URL format")
    val serverUrl: String,
    @field:NotBlank(message = "Topic is required")
    @field:Pattern(regexp = "^[-_A-Za-z0-9]{1,64}$", message = "Invalid topic")
    val topic: String,
    val accessToken: String? = null,
    val removeAccessToken: Boolean? = false,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelGotifyRequest(
    @field:NotBlank(message = "Server URL is required")
    @field:URL(message = "Invalid URL format")
    val serverUrl: String,
    @field:NotBlank(message = "Application token is required", groups = [OnCreate::class])
    val appToken: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelPagerDutyRequest(
    @field:NotBlank(message = "Integration key is required", groups = [OnCreate::class])
    @field:Size(max = 255, message = "Integration key is too long")
    val routingKey: String? = null,
    @field:Pattern(regexp = "^(critical|error|warning|info)?$", message = "Severity must be critical, error, warning or info")
    val severity: String? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelMatrixRequest(
    @field:NotBlank(message = "Homeserver URL is required")
    @field:URL(message = "Invalid URL format")
    val homeserverUrl: String,
    @field:NotBlank(message = "Access token is required", groups = [OnCreate::class])
    @field:Size(max = 1024, message = "Access token is too long")
    val accessToken: String? = null,
    @field:NotBlank(message = "Room id is required")
    @field:Pattern(regexp = "^\\s*![^\\s:]+(:\\S+)?\\s*$", message = "Invalid room id (expected !abcdef:example.org)")
    val roomId: String,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelPushoverRequest(
    @field:NotBlank(message = "Application token is required", groups = [OnCreate::class])
    @field:Pattern(regexp = "^\\s*([A-Za-z0-9]{30})?\\s*$", message = "Invalid application token (30 letters and digits)")
    val appToken: String? = null,
    @field:NotBlank(message = "User key is required", groups = [OnCreate::class])
    @field:Pattern(regexp = "^\\s*([A-Za-z0-9]{30})?\\s*$", message = "Invalid user or group key (30 letters and digits)")
    val userKey: String? = null,
    @field:Pattern(regexp = "^(normal|high|emergency)?$", message = "Priority must be normal, high or emergency")
    val priority: String? = null,
    @field:Min(value = 30, message = "Pushover repeats an alert every 30 seconds at most")
    @field:Max(value = 10_800, message = "The repeat interval must be at most 10800 seconds")
    val retrySeconds: Int? = null,
    @field:Min(value = 30, message = "The repeat duration must be at least 30 seconds")
    @field:Max(value = 10_800, message = "Pushover repeats an alert for 10800 seconds (3 hours) at most")
    val expireSeconds: Int? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class ValidNotificationChannelWebPushRequest(
    @field:NotEmpty(message = "Add at least one browser")
    @field:Size(max = 50, message = "50 browsers at most")
    @field:Valid
    val subscriptions: List<WebPushSubscriptionRequest>? = null,
) : BaseSaveNotificationRequest()

@RegisterForReflection
data class WebPushSubscriptionRequest(
    @field:NotBlank(message = "Invalid push endpoint")
    @field:Pattern(regexp = "^https://\\S+$", message = "Invalid push endpoint")
    val endpoint: String = "",
    @field:Pattern(regexp = "^[A-Za-z0-9_-]*={0,2}$", message = "Invalid subscription key")
    val p256dh: String? = null,
    @field:Pattern(regexp = "^[A-Za-z0-9_-]*={0,2}$", message = "Invalid subscription secret")
    val auth: String? = null,
    @field:Size(max = 100)
    val label: String? = null,
)

@RegisterForReflection
data class ValidNotificationChannelMailRequest(
    @field:NotBlank(message = "Hostname is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    val hostname: String,
    @field:Min(1)
    @field:NotNull(message = "Port is required")
    var port: Int,
    var starttls: Boolean? = false,
    var security: SmtpSecurity? = null,
    // Empty for a server without authentication, such as an internal relay.
    var username: String? = null,
    var password: String? = null,
    @field:NotBlank(message = "From address is required")
    @field:Email(message = "Invalid email format")
    var from: String,
    @field:NotBlank(message = "To address is required")
    @field:EmailList(message = "Invalid email list format")
    var to: String,
) : BaseSaveNotificationRequest() {
    @AssertTrue(message = "A password needs a username: fill in both, or neither for a server without authentication")
    @JsonIgnore
    fun isPasswordWithUsername(): Boolean = password.isNullOrBlank() || !username.isNullOrBlank()
}
