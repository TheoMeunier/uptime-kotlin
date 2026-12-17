package fr.tmenier.api.probes.requests

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import fr.tmenier.core.probes.checks.udp.UdpPayload
import fr.tmenier.databases.probes.model.DnsRecordType
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.HttpStatusCode
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.databases.probes.model.SmtpSecurity
import fr.tmenier.databases.probes.model.SnmpAuthProtocol
import fr.tmenier.databases.probes.model.SnmpCondition
import fr.tmenier.databases.probes.model.SnmpPrivProtocol
import fr.tmenier.databases.probes.model.SnmpVersion
import fr.tmenier.databases.probes.model.UdpDataFormat
import fr.tmenier.databases.settings.model.LogRetention
import fr.tmenier.platform.validation.HostnameOrIp
import fr.tmenier.platform.validation.UrlOrIp
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import jakarta.validation.groups.Default
import org.hibernate.validator.constraints.IpAddress
import java.util.UUID

interface OnCreate : Default

interface OnUpdate : Default

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "protocol", visible = true)
@JsonSubTypes(
    JsonSubTypes.Type(value = ValidProbeProtocolHttpRequest::class, name = "HTTP"),
    JsonSubTypes.Type(value = ValidProbeProtocolTcpRequest::class, name = "TCP"),
    JsonSubTypes.Type(value = ValidProbeProtocolUdpRequest::class, name = "UDP"),
    JsonSubTypes.Type(value = ValidProbeProtocolDnsRequest::class, name = "DNS"),
    JsonSubTypes.Type(value = ValidProbeProtocolPingRequest::class, name = "PING"),
    JsonSubTypes.Type(value = ValidProbeProtocolPostgreSqlRequest::class, name = "POSTGRESQL"),
    JsonSubTypes.Type(value = ValidProbeProtocolSqlServerRequest::class, name = "MICROSOFT SQL SERVER"),
    JsonSubTypes.Type(value = ValidProbeProtocolMySqlRequest::class, name = "MYSQL / MARIADB"),
    JsonSubTypes.Type(value = ValidProbeProtocolRedisRequest::class, name = "REDIS"),
    JsonSubTypes.Type(value = ValidProbeProtocolMongoDbRequest::class, name = "MONGODB"),
    JsonSubTypes.Type(value = ValidProbeProtocolOracleRequest::class, name = "ORACLE"),
    JsonSubTypes.Type(value = ValidProbeProtocolWebSocketUpgradeRequest::class, name = "WEBSOCKET UPGRADE"),
    JsonSubTypes.Type(value = ValidProbeProtocolDockerContainerRequest::class, name = "DOCKER CONTAINER"),
    JsonSubTypes.Type(value = ValidProbeProtocolDockerServiceRequest::class, name = "DOCKER SERVICE"),
    JsonSubTypes.Type(value = ValidProbeProtocolSmtpRequest::class, name = "SMTP"),
    JsonSubTypes.Type(value = ValidProbeProtocolKafkaRequest::class, name = "KAFKA PRODUCER"),
    JsonSubTypes.Type(value = ValidProbeProtocolRabbitMqRequest::class, name = "RABBITMQ"),
    JsonSubTypes.Type(value = ValidProbeProtocolMqttRequest::class, name = "MQTT"),
    JsonSubTypes.Type(value = ValidProbeProtocolSnmpRequest::class, name = "SNMP"),
    JsonSubTypes.Type(value = ValidProbeProtocolSftpRequest::class, name = "SFTP"),
    JsonSubTypes.Type(value = ValidProbeProtocolPushRequest::class, name = "PUSH"),
)
@RegisterForReflection
sealed class BaseSaveProbeRequest {
    @field:NotBlank(message = "Name is required")
    lateinit var name: String

    @field:NotNull(message = "Interval is required")
    @field:Min(value = 10, message = "Interval must be at least 10 seconds")
    @field:Max(value = 3600, message = "Interval must be at most 3600 seconds")
    var interval: Int? = null

    @field:NotNull(message = "Protocol is required")
    lateinit var protocol: ProbeProtocol

    @field:NotNull(message = "Retry is required")
    @field:Min(value = 1, message = "Retry must be at least 1")
    @field:Max(value = 10, message = "Retry must be at most 10")
    @field:Positive(message = "Retry must be greater than 0")
    var retry: Int? = null

    @field:Min(value = 1, message = "Timeout must be at least 1 second")
    @field:Max(value = 120, message = "Timeout must be at most 120 seconds")
    var timeout: Int = 5

    @AssertTrue(message = "Timeout must be shorter than the interval")
    @JsonIgnore
    fun isTimeoutShorterThanInterval(): Boolean = interval == null || timeout < interval!!

    @field:NotNull(message = "Interval Retry is required")
    @field:Min(value = 1, message = "Interval Retry must be at least 1 second")
    @field:Max(value = 3600, message = "Interval Retry must be at most 3600 seconds")
    var intervalRetry: Int? = null

    @field:NotNull(message = "Active is required")
    var enabled: Boolean? = false

    @field:Size(min = 10, message = "Description must be at least 10 characters long")
    var description: String? = null

    val notifications: List<UUID> = emptyList()

    var tagIds: List<UUID>? = null

    @field:Min(value = 0, message = "Alert repeat must be 0 or a positive number of seconds")
    @field:Max(value = 86_400, message = "Alert repeat must be at most 86400 seconds")
    var alertRepeatSeconds: Int = 0

    @AssertTrue(message = "Alert repeat must be 0 (disabled) or at least 60 seconds")
    @JsonIgnore
    fun isAlertRepeatValid(): Boolean = alertRepeatSeconds == 0 || alertRepeatSeconds >= 60

    var logRetentionDays: Int? = null

    @AssertTrue(message = "Log retention must be empty (inherit), 0 (keep forever) or between 30 and 3650 days")
    @JsonIgnore
    fun isLogRetentionValid(): Boolean = LogRetention.isValidOverride(logRetentionDays)
}

@RegisterForReflection
data class ValidProbeProtocolHttpRequest(
    @field:NotBlank(message = "Url is required")
    @field:UrlOrIp(message = "Invalid URL or IP format")
    var url: String,
    val notificationCertificate: Boolean,
    val ignoreCertificateErrors: Boolean,
    @field:Size(min = 1, message = "At least one HTTP code is required")
    val httpCodeAllowed: List<HttpStatusCode> = emptyList(),
    val method: HttpMethod = HttpMethod.GET,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
    val authentication: ProbeContent.HttpAuthentication? = null,
    val assertions: List<ProbeContent.HttpAssertion> = emptyList(),
    val followRedirects: Boolean = true,
    @field:Positive(message = "Maximum latency must be greater than 0")
    @field:Max(value = 5_000, message = "Maximum latency must be at most 5000 ms")
    val maxLatencyMs: Long? = null,
    @field:Min(7)
    @field:Max(30)
    val tlsExpiryWarningDays: Int = 30,
    val steps: List<ProbeContent.HttpStep> = emptyList(),
) : BaseSaveProbeRequest() {
    @AssertTrue(message = "TLS expiry warning must be 30, 15, or 7 days")
    @JsonIgnore
    fun isTlsExpiryWarningValid(): Boolean = tlsExpiryWarningDays in setOf(30, 15, 7)
}

@RegisterForReflection
data class ValidProbeProtocolWebSocketUpgradeRequest(
    @field:NotBlank(message = "WebSocket URL is required")
    @field:Pattern(
        regexp = "\\s*wss?://[^\\s/?#]+\\S*\\s*",
        message = "WebSocket URL must start with ws:// or wss://",
    )
    val url: String = "",
    val ignoreCertificateErrors: Boolean = false,
    @field:Size(max = 255, message = "WebSocket subprotocol must be at most 255 characters")
    @field:Pattern(
        regexp = "\\s*[!#$%&'*+.^_`|~0-9A-Za-z-]*\\s*",
        message = "Invalid WebSocket subprotocol",
    )
    val subprotocol: String? = null,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolTcpRequest(
    @field:NotBlank(message = "Url is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    var url: String,
    @field:Min(1)
    @field:Max(65535)
    val tcpPort: Int,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolUdpRequest(
    @field:NotBlank(message = "UDP hostname is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    val hostname: String = "",
    @field:Min(value = 1, message = "UDP port must be at least 1")
    @field:Max(value = 65535, message = "UDP port must be at most 65535")
    val port: Int,
    val format: UdpDataFormat = UdpDataFormat.TEXT,
    @field:Size(max = 4096, message = "UDP payload must be at most 4096 characters")
    val payload: String? = null,
    val requireResponse: Boolean = true,
    @field:Size(max = 1024, message = "Expected response must be at most 1024 characters")
    val expectedResponse: String? = null,
) : BaseSaveProbeRequest() {
    @AssertTrue(message = "Hexadecimal payload must be made of complete bytes, e.g. 1b 00 ff")
    @JsonIgnore
    fun isPayloadValid(): Boolean = UdpPayload.isValid(payload.orEmpty(), format)

    @AssertTrue(message = "Hexadecimal expected response must be made of complete bytes, e.g. 1b 00 ff")
    @JsonIgnore
    fun isExpectedResponseValid(): Boolean = !requireResponse || UdpPayload.isValid(expectedResponse.orEmpty(), format)
}

@RegisterForReflection
data class ValidProbeProtocolDnsRequest(
    @field:NotBlank(message = "Url is required")
    @field:UrlOrIp(message = "Invalid URL or IP format")
    var hostname: String,
    @field:Min(1)
    @field:Max(65535)
    val dnsPort: Int,
    @field:IpAddress()
    val dnsServer: String,
    val recordType: DnsRecordType,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolPingRequest(
    @field:NotBlank(message = "Hostname or IP address is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    var ip: String,
    @field:Min(1)
    @field:Max(60)
    val pingHeartbeatInterval: Int,
    @field:Min(1)
    @field:Max(10)
    val pingMaxPacket: Int,
    @field:Min(32)
    @field:Max(65500)
    val pingSize: Int,
    @field:Min(1)
    @field:Max(60)
    val pingDelay: Int,
    val pingNumericOutput: Boolean,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolPostgreSqlRequest(
    @field:NotBlank(
        message = "PostgreSQL connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|postgres(?:ql)?://[^\\s]+)",
        message = "Invalid PostgreSQL connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "PostgreSQL query is required")
    val query: String = "SELECT 1",
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolSqlServerRequest(
    @field:NotBlank(
        message = "Microsoft SQL Server connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|(?:sqlserver|mssql)://[^\\s]+)",
        message = "Invalid Microsoft SQL Server connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "Microsoft SQL Server query is required")
    val query: String = "SELECT 1",
) : BaseSaveProbeRequest()

data class ValidProbeProtocolMySqlRequest(
    @field:NotBlank(
        message = "MySQL/MariaDB connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|(?:mysql|mariadb)://[^\\s]+)",
        message = "Invalid MySQL/MariaDB connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "MySQL/MariaDB query is required")
    val query: String = "SELECT 1",
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolRedisRequest(
    @field:NotBlank(
        message = "Redis connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|rediss?://[^\\s]+)",
        message = "Invalid Redis connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "Redis command is required")
    val command: String = "PING",
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolMongoDbRequest(
    @field:NotBlank(
        message = "MongoDB connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|mongodb(?:\\+srv)?://[^\\s]+)",
        message = "Invalid MongoDB connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "MongoDB command is required")
    @field:Pattern(
        regexp = "\\s*\\{[\\s\\S]*}\\s*",
        message = "MongoDB command must be a JSON document",
    )
    val command: String = ProbeContent.MongoDb.DEFAULT_MONGODB_COMMAND,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolOracleRequest(
    @field:NotBlank(
        message = "Oracle connection string is required",
        groups = [OnCreate::class],
    )
    @field:Pattern(
        regexp = "(?:|oracle://[^\\s]+)",
        message = "Invalid Oracle connection string",
    )
    val connectionString: String = "",
    @field:NotBlank(message = "Oracle query is required")
    val query: String = ProbeContent.Oracle.DEFAULT_ORACLE_QUERY,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolDockerContainerRequest(
    @field:NotBlank(message = "Container name is required")
    @field:Pattern(
        regexp = "\\s*/?[a-zA-Z0-9][a-zA-Z0-9_.-]*\\s*",
        message = "Invalid container name or ID",
    )
    val containerName: String = "",
    @field:NotBlank(message = "Docker host is required")
    @field:Pattern(
        regexp = "\\s*(?:unix:///\\S+|(?:tcp|https?)://[^\\s/?#]+/?)\\s*",
        message = "Docker host must look like unix:///var/run/docker.sock or tcp://host:2375",
    )
    val dockerHost: String = ProbeContent.DockerContainer.DEFAULT_DOCKER_HOST,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolDockerServiceRequest(
    @field:NotBlank(message = "Service name is required")
    @field:Pattern(
        regexp = "\\s*[a-zA-Z0-9][a-zA-Z0-9_.-]*\\s*",
        message = "Invalid service name or ID",
    )
    val serviceName: String = "",
    @field:NotBlank(message = "Docker host is required")
    @field:Pattern(
        regexp = "\\s*(?:unix:///\\S+|(?:tcp|https?)://[^\\s/?#]+/?)\\s*",
        message = "Docker host must look like unix:///var/run/docker.sock or tcp://host:2375",
    )
    val dockerHost: String = ProbeContent.DockerContainer.DEFAULT_DOCKER_HOST,
    @field:Min(value = 1, message = "Minimum available replicas must be at least 1%")
    @field:Max(value = 100, message = "Minimum available replicas must be at most 100%")
    val minAvailablePercent: Int = ProbeContent.DockerService.DEFAULT_MIN_AVAILABLE_PERCENT,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolSmtpRequest(
    @field:NotBlank(message = "SMTP hostname is required")
    val hostname: String,
    @field:Min(value = 1, message = "SMTP port must be at least 1")
    @field:Max(value = 65535, message = "SMTP port must be at most 65535")
    val port: Int,
    @field:NotNull(message = "SMTP security is required")
    val security: SmtpSecurity,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolKafkaRequest(
    @field:NotBlank(message = "At least one Kafka broker is required")
    val brokers: String,
    @field:NotBlank(message = "Kafka topic is required")
    val topic: String,
    @field:NotBlank(message = "Kafka producer message is required")
    val message: String,
    val ssl: Boolean = false,
    val allowAutoTopicCreation: Boolean = false,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolRabbitMqRequest(
    @field:NotBlank(message = "At least one RabbitMQ management node is required")
    val managementNodes: String,
    @field:NotBlank(message = "RabbitMQ username is required")
    val username: String,
    @field:NotBlank(
        message = "RabbitMQ password is required",
        groups = [OnCreate::class],
    )
    val password: String = "",
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolMqttRequest(
    @field:NotBlank(message = "MQTT URL is required")
    @field:Size(max = 2048, message = "MQTT URL must be at most 2048 characters")
    @field:Pattern(
        regexp = "\\s*(?i:mqtts?|wss?)://[^\\s/?#]+\\S*\\s*",
        message = "MQTT URL must use the format [mqtt,mqtts,ws,wss]://hostname",
    )
    val url: String = "",
    val ignoreCertificateErrors: Boolean = false,
    @field:Size(max = 255, message = "MQTT username must be at most 255 characters")
    val username: String? = null,
    @field:Size(max = 1024, message = "MQTT password must be at most 1024 characters")
    val password: String? = null,
    @field:Size(max = 128, message = "MQTT client ID must be at most 128 characters")
    @field:Pattern(regexp = "\\s*[\\x21-\\x7E]*\\s*", message = "MQTT client ID must not contain spaces")
    val clientId: String? = null,
    @field:Size(max = 255, message = "MQTT topic must be at most 255 characters")
    @field:Pattern(
        regexp = "\\s*(?:[^\\s+#\$\\u0000][^+#\\u0000]*)?",
        message = "MQTT topic must not contain wildcards (+, #) nor start with $",
    )
    val topic: String? = null,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolSnmpRequest(
    @field:NotBlank(message = "SNMP host is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    val host: String = "",
    @field:Min(value = 1, message = "SNMP port must be at least 1")
    @field:Max(value = 65535, message = "SNMP port must be at most 65535")
    val port: Int = ProbeContent.Snmp.DEFAULT_SNMP_PORT,
    val version: SnmpVersion = SnmpVersion.V2C,
    @field:Size(max = 255, message = "SNMP community must be at most 255 characters")
    val community: String? = null,
    @field:NotBlank(message = "OID is required")
    @field:Pattern(
        regexp = "\\s*\\.?[0-2](\\.\\d{1,10}){1,127}\\s*",
        message = "OID must be numeric, e.g. 1.3.6.1.2.1.1.3.0",
    )
    val oid: String = "",
    val condition: SnmpCondition = SnmpCondition.ANY,
    @field:Size(max = 255, message = "Expected value must be at most 255 characters")
    val expectedValue: String? = null,
    @field:Size(max = 32, message = "SNMPv3 username must be at most 32 characters")
    val username: String? = null,
    val authProtocol: SnmpAuthProtocol = SnmpAuthProtocol.NONE,
    @field:Size(max = 255, message = "SNMPv3 authentication password must be at most 255 characters")
    val authPassword: String? = null,
    val privProtocol: SnmpPrivProtocol = SnmpPrivProtocol.NONE,
    @field:Size(max = 255, message = "SNMPv3 privacy password must be at most 255 characters")
    val privPassword: String? = null,
) : BaseSaveProbeRequest() {
    @AssertTrue(message = "An expected value is required for this condition")
    @JsonIgnore
    fun isExpectedValuePresent(): Boolean = condition == SnmpCondition.ANY || !expectedValue.isNullOrBlank()

    @AssertTrue(message = "Greater and less than conditions need a numeric expected value")
    @JsonIgnore
    fun isExpectedValueNumeric(): Boolean = condition !in NUMERIC_CONDITIONS || expectedValue?.trim()?.toBigDecimalOrNull() != null

    @AssertTrue(message = "SNMPv3 username is required")
    @JsonIgnore
    fun isUsernamePresent(): Boolean = version != SnmpVersion.V3 || !username.isNullOrBlank()

    @AssertTrue(message = "SNMPv3 encryption requires authentication")
    @JsonIgnore
    fun isPrivacyAuthenticated(): Boolean = version != SnmpVersion.V3 || privProtocol == SnmpPrivProtocol.NONE || authProtocol != SnmpAuthProtocol.NONE

    @AssertTrue(message = "SNMPv3 passwords must be at least 8 characters")
    @JsonIgnore
    fun isPasswordLengthValid(): Boolean = listOf(authPassword, privPassword).all { it.isNullOrEmpty() || it.length >= 8 }

    private companion object {
        val NUMERIC_CONDITIONS =
            setOf(
                SnmpCondition.GREATER_THAN,
                SnmpCondition.GREATER_OR_EQUAL,
                SnmpCondition.LESS_THAN,
                SnmpCondition.LESS_OR_EQUAL,
            )
    }
}

@RegisterForReflection
data class ValidProbeProtocolSftpRequest(
    @field:NotBlank(message = "SFTP hostname is required")
    @field:Pattern(
        regexp = "\\s*(?:[^\\s/@\\[\\]]+|\\[[0-9A-Fa-f:.]+])\\s*",
        message = "Invalid SFTP hostname",
    )
    val hostname: String,
    @field:Min(value = 1, message = "SFTP port must be at least 1")
    @field:Max(value = 65535, message = "SFTP port must be at most 65535")
    val port: Int = ProbeContent.Sftp.DEFAULT_SFTP_PORT,
    @field:NotBlank(message = "SFTP username is required")
    @field:Size(max = 255, message = "SFTP username must be at most 255 characters")
    val username: String,
    @field:NotNull(message = "SFTP authentication method is required")
    val authMethod: SftpAuthMethod = SftpAuthMethod.PASSWORD,
    @field:Size(max = 1024, message = "SFTP password must be at most 1024 characters")
    val password: String = "",
    @field:Size(max = 16384, message = "SFTP private key must be at most 16384 characters")
    @field:Pattern(
        regexp = "(?s)\\s*|.*(?:-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----|PuTTY-User-Key-File-).*",
        message = "Invalid SFTP private key: paste the whole key, OpenSSH, PEM or PuTTY format",
    )
    val privateKey: String = "",
    @field:Size(max = 1024, message = "SFTP private key passphrase must be at most 1024 characters")
    val privateKeyPassphrase: String = "",
    @field:Pattern(
        regexp = "\\s*|\\s*(?:SHA256:)?[A-Za-z0-9+/]{43}=?\\s*",
        message = "Invalid host key fingerprint: expected SHA256:… as printed by ssh-keygen -lf",
    )
    val hostKeyFingerprint: String? = null,
    @field:Size(max = 1024, message = "SFTP path must be at most 1024 characters")
    @field:Pattern(regexp = "[^\\r\\n\\u0000]*", message = "SFTP path must fit on one line")
    val path: String? = null,
) : BaseSaveProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolPushRequest(
    @field:Min(value = 60, message = "Expected period must be at least 60 seconds")
    @field:Max(value = 2_592_000, message = "Expected period must be at most 30 days")
    val periodSeconds: Int = 86_400,
    @field:Min(value = 0, message = "Grace period must be 0 or a positive number of seconds")
    @field:Max(value = 604_800, message = "Grace period must be at most 7 days")
    val graceSeconds: Int = 3_600,
) : BaseSaveProbeRequest() {
    init {
        interval = PUSH_EVALUATION_INTERVAL_SECONDS
        retry = 1
        intervalRetry = PUSH_EVALUATION_INTERVAL_SECONDS
    }

    companion object {
        const val PUSH_EVALUATION_INTERVAL_SECONDS = 60
    }
}
