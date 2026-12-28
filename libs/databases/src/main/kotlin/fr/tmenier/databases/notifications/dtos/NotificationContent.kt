package fr.tmenier.databases.notifications.dtos

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.SmtpSecurity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
sealed interface NotificationContent {
    @RegisterForReflection
    data class Discord(
        val webhookUrl: String,
        val username: String?,
    ) : NotificationContent

    @RegisterForReflection
    data class Webhook(
        val method: HttpMethod,
        val url: String,
        @field:JsonInclude(JsonInclude.Include.NON_EMPTY)
        val headers: Map<String, String> = emptyMap(),
        @field:JsonInclude(JsonInclude.Include.NON_EMPTY)
        val body: String? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class Teams(
        val webhookUrl: String,
        val username: String?,
    ) : NotificationContent

    @RegisterForReflection
    data class Slack(
        val webhookUrl: String,
        val username: String?,
    ) : NotificationContent

    @RegisterForReflection
    data class Telegram(
        val botToken: String,
        val chatId: String,
        val messageThreadId: Long? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class Ntfy(
        val serverUrl: String,
        val topic: String,
        val accessToken: String? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class Gotify(
        val serverUrl: String,
        val appToken: String,
    ) : NotificationContent

    @RegisterForReflection
    data class PagerDuty(
        val routingKey: String,
        val severity: String? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class Matrix(
        val homeserverUrl: String,
        val accessToken: String,
        val roomId: String,
    ) : NotificationContent

    @RegisterForReflection
    data class Pushover(
        val appToken: String,
        val userKey: String,
        val priority: String? = null,
        val retrySeconds: Int? = null,
        val expireSeconds: Int? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class Mattermost(
        val webhookUrl: String,
        val username: String? = null,
        val channel: String? = null,
    ) : NotificationContent

    @RegisterForReflection
    data class WebPush(
        val subscriptions: List<WebPushSubscription> = emptyList(),
    ) : NotificationContent

    @RegisterForReflection
    data class Mail(
        val hostname: String,
        val port: Int,
        val starttls: Boolean = false,
        val username: String? = null,
        @field:JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        val password: String? = null,
        val from: String,
        val to: String,
        val cc: List<String>? = null,
        val security: SmtpSecurity? = null,
    ) : NotificationContent {
        fun resolvedSecurity(): SmtpSecurity = security ?: if (starttls) SmtpSecurity.STARTTLS else SmtpSecurity.IGNORE_TLS
    }
}
