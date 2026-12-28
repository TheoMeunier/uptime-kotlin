package fr.tmenier.core.notifications.channels.email

import fr.tmenier.core.notifications.channels.email.EmailTemplate.Row
import fr.tmenier.core.notifications.service.TypedNotificationInterfaces
import fr.tmenier.databases.notifications.dtos.NotificationContent
import fr.tmenier.databases.notifications.model.NotificationChannel
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.model.SmtpSecurity
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.time.DisplayDateFormatter
import fr.tmenier.platform.time.toHumanReadable
import fr.tmenier.platform.validation.EmailListValidator
import io.vertx.core.Vertx
import io.vertx.ext.mail.LoginOption
import io.vertx.ext.mail.MailClient
import io.vertx.ext.mail.MailConfig
import io.vertx.ext.mail.MailMessage
import io.vertx.ext.mail.StartTLSOptions
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import org.jboss.logging.Logger
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class EmailNotificationService(
    private val vertx: Vertx,
    private val logger: Logger,
    private val encryptionService: EncryptionService,
    private val dates: DisplayDateFormatter,
    @param:ConfigProperty(name = "uptime.version", defaultValue = "dev")
    version: String,
) : TypedNotificationInterfaces<NotificationContent.Mail> {
    private val version: String? = version.trim().takeUnless { it.isEmpty() || it == "dev" }

    override fun sendSuccess(
        content: NotificationContent.Mail,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ) {
        send(content, successEmail(probe, result, downtime))
        logger.info("Success mail sent to ${content.to} for probe ${probe.name}")
    }

    override fun sendFailure(
        content: NotificationContent.Mail,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        send(content, failureEmail(probe, result))
        logger.info("Failure notification sent to ${content.to} for probe ${probe.name}")
    }

    override fun sendDegraded(
        content: NotificationContent.Mail,
        probe: ProbeDTO,
        result: ProbeResult,
    ) {
        send(content, failureEmail(probe, result))
        logger.info("Degraded notification sent to ${content.to} for probe ${probe.name}")
    }

    override fun sendReminder(
        content: NotificationContent.Mail,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) {
        send(content, reminderEmail(probe, result, reminderIndex))
        logger.info("Reminder #$reminderIndex sent to ${content.to} for probe ${probe.name}")
    }

    override fun sendTest(content: NotificationContent.Mail) {
        send(content, testEmail(content, Instant.now()))
        logger.info("Test mail sent successfully to ${content.to}")
    }

    override fun getNotificationType() = NotificationChannel.MAIL.name

    internal fun failureEmail(
        probe: ProbeDTO,
        result: ProbeResult,
    ): EmailBody {
        val degraded = result.status == ProbeMonitorLogStatus.DEGRADED || result.status == ProbeMonitorLogStatus.WARNING
        val state = if (degraded) "degraded" else "down"
        return EmailTemplate.render(
            EmailTemplate.Content(
                tone = if (degraded) EmailTone.DEGRADED else EmailTone.DOWN,
                badge = if (degraded) "Degraded" else "Down",
                subject = "${if (degraded) "🟡" else "🔴"} ${probe.name} is $state",
                headline = "${probe.name} is $state",
                intro =
                    if (degraded) {
                        "Uptime Kotlin detected that this monitor only works partially at ${dates.format(result.runAt)}."
                    } else {
                        "Uptime Kotlin detected a problem on this monitor at ${dates.format(result.runAt)}."
                    },
                rows =
                    probeRows(probe) +
                        listOfNotNull(
                            result.statusCode?.let { Row("HTTP status", it.toString()) },
                            result.responseTime.takeIf { it > 0 }?.let { Row("Response time", "$it ms") },
                            Row("Detected at", dates.format(result.runAt)),
                        ),
                detailsLabel = "Error",
                details = result.message,
                version = version,
            ),
        )
    }

    internal fun reminderEmail(
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ): EmailBody =
        EmailTemplate.render(
            EmailTemplate.Content(
                tone = EmailTone.STILL_DOWN,
                badge = "Still down · reminder #$reminderIndex",
                subject = "🟠 ${probe.name} is still down (reminder #$reminderIndex)",
                headline = "${probe.name} is still down",
                intro = "The monitor has not recovered yet. Last check: ${dates.format(result.runAt)}.",
                rows =
                    probeRows(probe) +
                        listOfNotNull(
                            result.statusCode?.let { Row("HTTP status", it.toString()) },
                            Row("Reminder", "#$reminderIndex"),
                            Row("Last check", dates.format(result.runAt)),
                        ),
                detailsLabel = "Last error",
                details = result.message,
                version = version,
            ),
        )

    internal fun successEmail(
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    ): EmailBody {
        val down = downtime?.toHumanReadable()
        val degraded = result.status == ProbeMonitorLogStatus.DEGRADED
        val state = if (degraded) "back, but degraded" else "back up"
        return EmailTemplate.render(
            EmailTemplate.Content(
                tone = if (degraded) EmailTone.DEGRADED else EmailTone.UP,
                badge = if (degraded) "Degraded" else "Up",
                subject = "${if (degraded) "🟡" else "✅"} ${probe.name} is $state" + (down?.let { " (down for $it)" } ?: ""),
                headline = "${probe.name} is $state",
                intro =
                    when {
                        degraded -> "The monitor answers again but only partially: ${result.message}"
                        down != null -> "The monitor recovered after $down of downtime."
                        else -> "The monitor is responding normally again."
                    },
                rows =
                    probeRows(probe) +
                        listOfNotNull(
                            down?.let { Row("Downtime", it) },
                            result.statusCode?.let { Row("HTTP status", it.toString()) },
                            Row("Response time", "${result.responseTime} ms"),
                            Row("Recovered at", dates.format(result.runAt)),
                        ),
                version = version,
            ),
        )
    }

    internal fun testEmail(
        content: NotificationContent.Mail,
        at: Instant,
    ): EmailBody =
        EmailTemplate.render(
            EmailTemplate.Content(
                tone = EmailTone.TEST,
                badge = "Test",
                subject = "Uptime Kotlin · test e-mail",
                headline = "Your e-mail notifications are working",
                intro = "This is a test message sent from Uptime Kotlin. Alerts for your monitors will look like this.",
                rows =
                    listOf(
                        Row("SMTP server", "${cleanHostname(content.hostname)}:${content.port}", monospace = true),
                        Row("From", content.from),
                        Row("Sent at", dates.format(at)),
                    ),
                version = version,
            ),
        )

    private fun probeRows(probe: ProbeDTO): List<Row> =
        listOfNotNull(
            Row("Monitor", probe.name),
            probe.url?.takeIf { it.isNotBlank() }?.let { Row("Target", it, monospace = true) },
            Row("Type", probe.protocol.value),
        )

    private fun send(
        content: NotificationContent.Mail,
        email: EmailBody,
    ) {
        val to = EmailListValidator.parse(content.to)
        val cc =
            content.cc
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
        val message =
            MailMessage()
                .setFrom("$SENDER_NAME <${content.from}>")
                .setTo(to)
                .setSubject(email.subject)
                .setText(email.text)
                .setHtml(email.html)
        if (cc.isNotEmpty()) message.setCc(cc)

        val client = createMailClient(content)
        val result =
            try {
                client
                    .sendMail(message)
                    .toCompletionStage()
                    .toCompletableFuture()
                    .join()
            } finally {
                client.close()
            }

        val rejected = rejectedRecipients(to + cc, result.recipients)
        if (rejected.isNotEmpty()) {
            logger.warn("SMTP server ${cleanHostname(content.hostname)} rejected recipients $rejected; mail delivered to ${result.recipients}")
        }
    }

    private companion object {
        const val SENDER_NAME = "Uptime Kotlin"
    }

    private fun cleanHostname(hostname: String) = hostname.removePrefix("https://").removePrefix("http://")

    private fun createMailClient(credential: NotificationContent.Mail): MailClient {
        val password = if (credential.username.isNullOrBlank()) null else encryptionService.decryptIfEncrypted(credential.password!!)
        return MailClient.create(vertx, mailConfig(credential, password))
    }

    internal fun rejectedRecipients(
        requested: List<String>,
        accepted: List<String>,
    ): List<String> {
        val acceptedLower = accepted.map { it.lowercase() }.toSet()
        return requested.filter { it.lowercase() !in acceptedLower }
    }

    internal fun mailConfig(
        credential: NotificationContent.Mail,
        password: String?,
    ): MailConfig {
        val security = credential.resolvedSecurity()
        return MailConfig().apply {
            this.hostname = cleanHostname(credential.hostname)
            port = credential.port
            isSsl = security == SmtpSecurity.SMTPS
            starttls = if (security == SmtpSecurity.STARTTLS) StartTLSOptions.REQUIRED else StartTLSOptions.DISABLED
            if (credential.username.isNullOrBlank()) {
                login = LoginOption.DISABLED
            } else {
                login = LoginOption.REQUIRED
                username = credential.username
                this.password = password
                authMethods = "LOGIN PLAIN"
            }
            isAllowRcptErrors = true
        }
    }
}
