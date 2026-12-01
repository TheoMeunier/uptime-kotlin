package tmenier.fr.common.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import tmenier.fr.common.enums.monitors.HttpCodeEnum
import tmenier.fr.common.enums.monitors.HttpMethodEnum
import tmenier.fr.common.enums.monitors.RecordDnsEnum
import tmenier.fr.common.enums.monitors.SftpAuthMethod
import tmenier.fr.common.enums.monitors.SmtpSecurity
import tmenier.fr.common.enums.monitors.SnmpAuthProtocol
import tmenier.fr.common.enums.monitors.SnmpCondition
import tmenier.fr.common.enums.monitors.SnmpPrivProtocol
import tmenier.fr.common.enums.monitors.SnmpVersion

@RegisterForReflection
sealed interface ProbeContent {
    @RegisterForReflection
    data class Http(
        val url: String,
        val notificationCertified: Boolean,
        val ignoreCertificateErrors: Boolean,
        val httpCodeAllowed: List<HttpCodeEnum>,
        val method: HttpMethodEnum = HttpMethodEnum.GET,
        val headers: Map<String, String> = emptyMap(),
        val body: String? = null,
        val authentication: HttpAuthentication? = null,
        val assertions: List<HttpAssertion> = emptyList(),
        val followRedirects: Boolean = true,
        val maxLatencyMs: Long? = null,
        val tlsExpiryWarningDays: Int = 30,
        val steps: List<HttpStep> = emptyList(),
    ) : ProbeContent

    @RegisterForReflection
    data class HttpStep(
        val name: String,
        val url: String,
        val method: HttpMethodEnum = HttpMethodEnum.GET,
        val headers: Map<String, String> = emptyMap(),
        val body: String? = null,
        val authentication: HttpAuthentication? = null,
        val httpCodeAllowed: List<HttpCodeEnum> = emptyList(),
        val assertions: List<HttpAssertion> = emptyList(),
        val followRedirects: Boolean? = null,
        val maxLatencyMs: Long? = null,
    )

    @RegisterForReflection
    data class HttpAuthentication(
        val type: HttpAuthenticationType,
        val username: String? = null,
        val password: String? = null,
        val token: String? = null,
    )

    enum class HttpAuthenticationType { BASIC, BEARER }

    @RegisterForReflection
    data class HttpAssertion(
        val type: HttpAssertionType,
        val expected: String,
        val path: String? = null,
        val header: String? = null,
    )

    enum class HttpAssertionType { TEXT_CONTAINS, JSON_EQUALS, RESPONSE_HEADER_EQUALS }

    @RegisterForReflection
    data class Dns(
        val hostname: String,
        val dnsPort: Int,
        val dnsServer: String,
        val recordType: RecordDnsEnum? = null,
    ) : ProbeContent

    @RegisterForReflection
    data class Ping(
        val ip: String,
        val pingMaxPacket: Int,
        val pingSize: Int,
        val pingDelay: Int,
        val pingNumericOutput: Boolean? = false,
    ) : ProbeContent

    @RegisterForReflection
    data class WebSocketUpgrade(
        val url: String,
        val ignoreCertificateErrors: Boolean = false,
        val subprotocol: String? = null,
    ) : ProbeContent

    @RegisterForReflection
    data class Tcp(
        val url: String,
        val tcpPort: Int,
    ) : ProbeContent

    @RegisterForReflection
    data class PostgreSql(
        val connectionString: String,
        val host: String,
        val query: String = "SELECT 1",
    ) : ProbeContent

    @RegisterForReflection
    data class SqlServer(
        val connectionString: String,
        val host: String,
        val query: String = "SELECT 1",
    ) : ProbeContent

    @RegisterForReflection
    data class MySql(
        val connectionString: String,
        val host: String,
        val query: String = "SELECT 1",
    ) : ProbeContent

    @RegisterForReflection
    data class Oracle(
        val connectionString: String,
        val host: String,
        val query: String = DEFAULT_ORACLE_QUERY,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_ORACLE_QUERY = "SELECT 1 FROM DUAL"
        }
    }

    @RegisterForReflection
    data class Redis(
        val connectionString: String,
        val host: String,
        val command: String = "PING",
    ) : ProbeContent

    @RegisterForReflection
    data class MongoDb(
        val connectionString: String,
        val host: String,
        val command: String = DEFAULT_MONGODB_COMMAND,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_MONGODB_COMMAND = "{\"ping\": 1}"
        }
    }

    @RegisterForReflection
    data class DockerContainer(
        val containerName: String,
        val dockerHost: String = DEFAULT_DOCKER_HOST,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_DOCKER_HOST = "unix:///var/run/docker.sock"
        }
    }

    @RegisterForReflection
    data class DockerService(
        val serviceName: String,
        val dockerHost: String = DockerContainer.DEFAULT_DOCKER_HOST,
        val minAvailablePercent: Int = DEFAULT_MIN_AVAILABLE_PERCENT,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_MIN_AVAILABLE_PERCENT = 100
        }
    }

    @RegisterForReflection
    data class Smtp(
        val hostname: String,
        val port: Int,
        val security: SmtpSecurity,
    ) : ProbeContent

    @RegisterForReflection
    data class Kafka(
        val brokers: String,
        val topic: String,
        val message: String,
        val ssl: Boolean = false,
        val allowAutoTopicCreation: Boolean = false,
    ) : ProbeContent

    @RegisterForReflection
    data class RabbitMq(
        val managementNodes: String,
        val username: String,
        val password: String,
    ) : ProbeContent

    @RegisterForReflection
    data class Mqtt(
        val url: String,
        val ignoreCertificateErrors: Boolean = false,
        val username: String? = null,
        val password: String? = null,
        val clientId: String? = null,
        val topic: String? = null,
    ) : ProbeContent

    @RegisterForReflection
    data class Snmp(
        val host: String,
        val port: Int = DEFAULT_SNMP_PORT,
        val version: SnmpVersion = SnmpVersion.V2C,
        val community: String? = null,
        val oid: String,
        val condition: SnmpCondition = SnmpCondition.ANY,
        val expectedValue: String? = null,
        val username: String? = null,
        val authProtocol: SnmpAuthProtocol = SnmpAuthProtocol.NONE,
        val authPassword: String? = null,
        val privProtocol: SnmpPrivProtocol = SnmpPrivProtocol.NONE,
        val privPassword: String? = null,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_SNMP_PORT = 161
        }
    }

    @RegisterForReflection
    data class Sftp(
        val hostname: String,
        val port: Int = DEFAULT_SFTP_PORT,
        val username: String,
        val authMethod: SftpAuthMethod = SftpAuthMethod.PASSWORD,
        val password: String = "",
        val privateKey: String = "",
        val privateKeyPassphrase: String = "",
        val hostKeyFingerprint: String? = null,
        val path: String? = null,
    ) : ProbeContent {
        companion object {
            const val DEFAULT_SFTP_PORT = 22
        }
    }

    @RegisterForReflection
    data class Push(
        val periodSeconds: Int,
        val graceSeconds: Int,
    ) : ProbeContent
}
