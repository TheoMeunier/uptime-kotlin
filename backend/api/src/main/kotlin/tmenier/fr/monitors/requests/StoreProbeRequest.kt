package tmenier.fr.monitors.requests

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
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
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.HttpCodeEnum
import tmenier.fr.common.enums.monitors.HttpMethodEnum
import tmenier.fr.common.enums.monitors.ModbusRegisterType
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.common.enums.monitors.RecordDnsEnum
import tmenier.fr.common.enums.monitors.SmtpSecurity
import tmenier.fr.common.utils.ModbusExpectedValue
import tmenier.fr.common.validations.HostnameOrIp
import tmenier.fr.common.validations.UrlOrIp
import tmenier.fr.databases.dtos.LogRetention
import java.util.UUID

interface OnCreate : Default

interface OnUpdate : Default

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "protocol", visible = true)
@JsonSubTypes(
    JsonSubTypes.Type(value = ValidProbeProtocolHttpRequest::class, name = "HTTP"),
    JsonSubTypes.Type(value = ValidProbeProtocolTcpRequest::class, name = "TCP"),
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
    JsonSubTypes.Type(value = ValidProbeProtocolPushRequest::class, name = "PUSH"),
    JsonSubTypes.Type(value = ValidProbeProtocolModbusTcpRequest::class, name = "MODBUS TCP"),
)
@RegisterForReflection
sealed class BaseStoreProbeRequest {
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
    val httpCodeAllowed: List<HttpCodeEnum> = emptyList(),
    val method: HttpMethodEnum = HttpMethodEnum.GET,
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
) : BaseStoreProbeRequest() {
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
) : BaseStoreProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolTcpRequest(
    @field:NotBlank(message = "Url is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    var url: String,
    @field:Min(1)
    @field:Max(65535)
    val tcpPort: Int,
) : BaseStoreProbeRequest()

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
    val recordType: RecordDnsEnum,
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolSmtpRequest(
    @field:NotBlank(message = "SMTP hostname is required")
    val hostname: String,
    @field:Min(value = 1, message = "SMTP port must be at least 1")
    @field:Max(value = 65535, message = "SMTP port must be at most 65535")
    val port: Int,
    @field:NotNull(message = "SMTP security is required")
    val security: SmtpSecurity,
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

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
) : BaseStoreProbeRequest()

@RegisterForReflection
data class ValidProbeProtocolModbusTcpRequest(
    @field:NotBlank(message = "Modbus host is required")
    @field:HostnameOrIp(message = "Invalid hostname or IP address")
    val host: String = "",
    @field:Min(value = 1, message = "Modbus port must be at least 1")
    @field:Max(value = 65535, message = "Modbus port must be at most 65535")
    val port: Int = ProbeContent.ModbusTcp.DEFAULT_PORT,
    @field:Min(value = 0, message = "Modbus unit ID must be between 0 and 255")
    @field:Max(value = 255, message = "Modbus unit ID must be between 0 and 255")
    val unitId: Int = ProbeContent.ModbusTcp.DEFAULT_UNIT_ID,
    @field:NotNull(message = "Modbus register type is required")
    val registerType: ModbusRegisterType = ModbusRegisterType.HOLDING_REGISTER,
    @field:Min(value = 0, message = "Modbus address must be between 0 and 65535")
    @field:Max(value = 65535, message = "Modbus address must be between 0 and 65535")
    val address: Int = 0,
    @field:Min(value = 1, message = "Modbus quantity must be at least 1")
    @field:Max(value = 125, message = "Modbus quantity must be at most 125")
    val count: Int = 1,
    @field:Size(max = 1024, message = "Expected value must be at most 1024 characters")
    val expectedValue: String? = null,
) : BaseStoreProbeRequest() {
    @AssertTrue(message = "Modbus address + quantity must not exceed 65536")
    @JsonIgnore
    fun isRangeValid(): Boolean = address + count <= MODBUS_ADDRESS_SPACE

    @AssertTrue(
        message =
            "Expected value must list one value per register read, separated by commas " +
                "(0-65535 for registers, 0/1 for coils and discrete inputs)",
    )
    @JsonIgnore
    fun isExpectedValueValid(): Boolean = runCatching { ModbusExpectedValue.parse(expectedValue, registerType, count) }.isSuccess

    private companion object {
        const val MODBUS_ADDRESS_SPACE = 65_536
    }
}

@RegisterForReflection
data class ValidProbeProtocolPushRequest(
    @field:Min(value = 60, message = "Expected period must be at least 60 seconds")
    @field:Max(value = 2_592_000, message = "Expected period must be at most 30 days")
    val periodSeconds: Int = 86_400,
    @field:Min(value = 0, message = "Grace period must be 0 or a positive number of seconds")
    @field:Max(value = 604_800, message = "Grace period must be at most 7 days")
    val graceSeconds: Int = 3_600,
) : BaseStoreProbeRequest() {
    init {
        interval = PUSH_EVALUATION_INTERVAL_SECONDS
        retry = 1
        intervalRetry = PUSH_EVALUATION_INTERVAL_SECONDS
    }

    companion object {
        const val PUSH_EVALUATION_INTERVAL_SECONDS = 60
    }
}
