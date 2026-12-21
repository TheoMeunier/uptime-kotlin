package fr.tmenier.api.probes.services

import fr.tmenier.api.probes.requests.BaseSaveProbeRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolDnsRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolDockerContainerRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolDockerServiceRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolHttpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolKafkaRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMongoDbRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMqttRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMySqlRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolOracleRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPingRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPostgreSqlRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPushRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolRabbitMqRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolRedisRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSftpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSmtpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSnmpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSqlServerRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolTcpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolUdpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolWebSocketUpgradeRequest
import fr.tmenier.core.probes.checks.mqtt.MqttUrl
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.databases.probes.model.SnmpAuthProtocol
import fr.tmenier.databases.probes.model.SnmpCondition
import fr.tmenier.databases.probes.model.SnmpPrivProtocol
import fr.tmenier.databases.probes.model.SnmpVersion
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped
import java.net.URI

@ApplicationScoped
class ResolveProbeContentService(
    private val encryptionService: EncryptionService,
) {
    fun resolve(
        request: BaseSaveProbeRequest,
        existingProbe: ProbeDTO? = null,
    ): ProbeContent =
        when (request) {
            is ValidProbeProtocolHttpRequest ->
                ProbeContentMapper.encryptSecrets(
                    ProbeContent.Http(
                        url = request.url,
                        notificationCertified = request.notificationCertificate,
                        ignoreCertificateErrors = request.ignoreCertificateErrors,
                        httpCodeAllowed = request.httpCodeAllowed,
                        method = request.method,
                        headers = request.headers,
                        body = request.body,
                        authentication = request.authentication,
                        assertions = request.assertions,
                        followRedirects = request.followRedirects,
                        maxLatencyMs = request.maxLatencyMs,
                        tlsExpiryWarningDays = request.tlsExpiryWarningDays,
                        steps = request.steps,
                    ),
                    ::encryptSecret,
                )

            is ValidProbeProtocolWebSocketUpgradeRequest ->
                ProbeContent.WebSocketUpgrade(
                    url = request.url.trim(),
                    ignoreCertificateErrors = request.ignoreCertificateErrors,
                    subprotocol = request.subprotocol?.trim()?.takeIf { it.isNotEmpty() },
                )

            is ValidProbeProtocolTcpRequest ->
                ProbeContent.Tcp(
                    url = request.url.trim().replaceFirst(LEGACY_SCHEME, ""),
                    tcpPort = request.tcpPort,
                )

            is ValidProbeProtocolUdpRequest ->
                ProbeContent.Udp(
                    hostname =
                        request.hostname
                            .trim()
                            .replaceFirst(LEGACY_SCHEME, "")
                            .removePrefix("[")
                            .removeSuffix("]"),
                    port = request.port,
                    format = request.format,
                    payload = request.payload?.takeIf { it.isNotEmpty() },
                    requireResponse = request.requireResponse,
                    expectedResponse = request.expectedResponse?.takeIf { it.isNotBlank() && request.requireResponse },
                )

            is ValidProbeProtocolDnsRequest ->
                ProbeContent.Dns(
                    hostname = request.hostname,
                    dnsPort = request.dnsPort,
                    dnsServer = request.dnsServer,
                    recordType = request.recordType,
                )

            is ValidProbeProtocolPingRequest ->
                ProbeContent.Ping(
                    ip = request.ip,
                    pingMaxPacket = request.pingMaxPacket,
                    pingSize = request.pingSize,
                    pingDelay = request.pingDelay,
                    pingNumericOutput = request.pingNumericOutput,
                )

            is ValidProbeProtocolPostgreSqlRequest -> {
                val connection =
                    resolveConnection(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.PostgreSql)?.connectionString,
                        kind = ConnectionKind.POSTGRESQL,
                    )
                ProbeContent.PostgreSql(
                    connectionString = connection.encrypted,
                    host = connection.target,
                    query = request.query,
                )
            }

            is ValidProbeProtocolSqlServerRequest -> {
                val connection =
                    resolveConnection(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.SqlServer)?.connectionString,
                        kind = ConnectionKind.SQL_SERVER,
                    )
                ProbeContent.SqlServer(
                    connectionString = connection.encrypted,
                    host = connection.target,
                    query = request.query,
                )
            }

            is ValidProbeProtocolMySqlRequest -> {
                val connection =
                    resolveConnection(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.MySql)?.connectionString,
                        kind = ConnectionKind.MYSQL,
                    )
                ProbeContent.MySql(
                    connectionString = connection.encrypted,
                    host = connection.target,
                    query = request.query,
                )
            }

            is ValidProbeProtocolOracleRequest -> {
                val connection =
                    resolveConnection(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.Oracle)?.connectionString,
                        kind = ConnectionKind.ORACLE,
                    )
                ProbeContent.Oracle(
                    connectionString = connection.encrypted,
                    host = connection.target,
                    query = request.query,
                )
            }

            is ValidProbeProtocolRedisRequest -> {
                val connection =
                    resolveConnection(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.Redis)?.connectionString,
                        kind = ConnectionKind.REDIS,
                    )
                ProbeContent.Redis(
                    connectionString = connection.encrypted,
                    host = connection.target,
                    command = request.command,
                )
            }

            is ValidProbeProtocolMongoDbRequest -> {
                val value =
                    resolveEncryptedValue(
                        incoming = request.connectionString,
                        existing = (existingProbe?.content as? ProbeContent.MongoDb)?.connectionString,
                        requiredMessage = "MongoDB connection string is required on creation",
                    )
                ProbeContent.MongoDb(
                    connectionString = value.encrypted,
                    host = mongoDbTarget(value.plainText),
                    command = request.command.trim(),
                )
            }

            is ValidProbeProtocolDockerContainerRequest ->
                ProbeContent.DockerContainer(
                    containerName = request.containerName.trim().removePrefix("/"),
                    dockerHost = request.dockerHost.trim().removeSuffix("/"),
                )

            is ValidProbeProtocolDockerServiceRequest ->
                ProbeContent.DockerService(
                    serviceName = request.serviceName.trim(),
                    dockerHost = request.dockerHost.trim().removeSuffix("/"),
                    minAvailablePercent = request.minAvailablePercent,
                )

            is ValidProbeProtocolSmtpRequest ->
                ProbeContent.Smtp(
                    hostname = request.hostname,
                    port = request.port,
                    security = request.security,
                )

            is ValidProbeProtocolKafkaRequest ->
                ProbeContent.Kafka(
                    brokers = request.brokers,
                    topic = request.topic,
                    message = request.message,
                    ssl = request.ssl,
                    allowAutoTopicCreation = request.allowAutoTopicCreation,
                )

            is ValidProbeProtocolRabbitMqRequest ->
                ProbeContent.RabbitMq(
                    managementNodes = request.managementNodes,
                    username = request.username,
                    password =
                        resolveEncryptedValue(
                            incoming = request.password,
                            existing = (existingProbe?.content as? ProbeContent.RabbitMq)?.password,
                            requiredMessage = "RabbitMQ password is required on creation",
                        ).encrypted,
                )

            is ValidProbeProtocolMqttRequest -> {
                val username = request.username?.trim()?.takeIf { it.isNotEmpty() }
                val url =
                    try {
                        MqttUrl.parse(request.url)
                    } catch (error: IllegalArgumentException) {
                        throw BadRequestException(error.message)
                    }
                ProbeContent.Mqtt(
                    url = request.url.trim(),
                    ignoreCertificateErrors = url.tls && request.ignoreCertificateErrors,
                    username = username,
                    password = mqttPassword(request.password, username, existingProbe?.content as? ProbeContent.Mqtt),
                    clientId = request.clientId?.trim()?.takeIf { it.isNotEmpty() },
                    topic = request.topic?.trim()?.takeIf { it.isNotEmpty() },
                )
            }

            is ValidProbeProtocolSnmpRequest -> resolveSnmp(request, existingProbe?.content as? ProbeContent.Snmp)

            is ValidProbeProtocolSftpRequest -> resolveSftp(request, existingProbe?.content as? ProbeContent.Sftp)

            is ValidProbeProtocolPushRequest ->
                ProbeContent.Push(
                    periodSeconds = request.periodSeconds,
                    graceSeconds = request.graceSeconds,
                )
        }

    private fun resolveSftp(
        request: ValidProbeProtocolSftpRequest,
        existing: ProbeContent.Sftp?,
    ): ProbeContent.Sftp {
        val kept = existing?.takeIf { it.authMethod == request.authMethod }
        val base =
            ProbeContent.Sftp(
                hostname =
                    request.hostname
                        .trim()
                        .removePrefix("[")
                        .removeSuffix("]"),
                port = request.port,
                username = request.username.trim(),
                authMethod = request.authMethod,
                hostKeyFingerprint = normalizeHostKeyFingerprint(request.hostKeyFingerprint),
                path = request.path?.trim()?.takeIf(String::isNotEmpty),
            )

        return when (request.authMethod) {
            SftpAuthMethod.PASSWORD ->
                base.copy(
                    password =
                        resolveEncryptedValue(
                            incoming = request.password.takeIf(String::isNotEmpty),
                            existing = kept?.password?.takeIf(String::isNotEmpty),
                            requiredMessage = "SFTP password is required",
                        ).encrypted,
                )

            SftpAuthMethod.PRIVATE_KEY -> {
                val newKey = request.privateKey.trim().takeIf(String::isNotEmpty)
                val privateKey =
                    resolveEncryptedValue(
                        incoming = newKey,
                        existing = kept?.privateKey?.takeIf(String::isNotEmpty),
                        requiredMessage = "SFTP private key is required",
                    )
                val storedPassphrase = if (newKey == null) kept?.privateKeyPassphrase?.takeIf(String::isNotEmpty) else null
                val passphrase =
                    if (request.privateKeyPassphrase.isEmpty() && storedPassphrase == null) {
                        ""
                    } else {
                        resolveEncryptedValue(
                            incoming = request.privateKeyPassphrase.takeIf(String::isNotEmpty),
                            existing = storedPassphrase,
                            requiredMessage = "SFTP private key passphrase is required",
                        ).encrypted
                    }
                base.copy(privateKey = privateKey.encrypted, privateKeyPassphrase = passphrase)
            }
        }
    }

    internal fun normalizeHostKeyFingerprint(value: String?): String? =
        value
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.removePrefix("SHA256:")
            ?.trimEnd('=')
            ?.let { "SHA256:$it" }

    private fun resolveSnmp(
        request: ValidProbeProtocolSnmpRequest,
        existing: ProbeContent.Snmp?,
    ): ProbeContent.Snmp {
        val v3 = request.version == SnmpVersion.V3
        val username =
            request.username
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                .takeIf { v3 }
        val auth = if (v3) request.authProtocol else SnmpAuthProtocol.NONE
        val priv = if (auth != SnmpAuthProtocol.NONE) request.privProtocol else SnmpPrivProtocol.NONE
        val sameUser = existing != null && existing.version == SnmpVersion.V3 && existing.username == username

        return ProbeContent.Snmp(
            host = request.host.trim(),
            port = request.port,
            version = request.version,
            community =
                if (v3) {
                    null
                } else {
                    resolveEncryptedValue(
                        incoming = request.community,
                        existing = existing?.takeIf { it.version != SnmpVersion.V3 }?.community,
                        requiredMessage = "SNMP community is required",
                    ).encrypted
                },
            oid = request.oid.trim().removePrefix("."),
            condition = request.condition,
            expectedValue = request.expectedValue?.trim()?.takeIf { it.isNotEmpty() && request.condition != SnmpCondition.ANY },
            username = username,
            authProtocol = auth,
            authPassword =
                if (auth == SnmpAuthProtocol.NONE) {
                    null
                } else {
                    resolveEncryptedValue(
                        incoming = request.authPassword,
                        existing = existing?.authPassword?.takeIf { sameUser },
                        requiredMessage = "SNMPv3 authentication password is required",
                    ).encrypted
                },
            privProtocol = priv,
            privPassword =
                if (priv == SnmpPrivProtocol.NONE) {
                    null
                } else {
                    resolveEncryptedValue(
                        incoming = request.privPassword,
                        existing = existing?.privPassword?.takeIf { sameUser },
                        requiredMessage = "SNMPv3 privacy password is required",
                    ).encrypted
                },
        )
    }

    private fun mqttPassword(
        incoming: String?,
        username: String?,
        existing: ProbeContent.Mqtt?,
    ): String? {
        if (username == null) return null
        val kept = existing?.password?.takeIf { existing.username == username }
        if (incoming.isNullOrEmpty() && kept == null) return null

        return resolveEncryptedValue(
            incoming = incoming,
            existing = kept,
            requiredMessage = "MQTT password is required",
        ).encrypted
    }

    private fun encryptSecret(value: String): String =
        runCatching { encryptionService.ensureEncrypted(value) }
            .getOrElse { throw BadRequestException("A secret was encrypted with an unknown key, type it again") }

    private fun resolveEncryptedValue(
        incoming: String?,
        existing: String?,
        requiredMessage: String,
    ): ResolvedEncryptedValue {
        val supplied = incoming?.takeIf(String::isNotBlank)
        val source = supplied ?: existing ?: throw BadRequestException(requiredMessage)
        val plainText = encryptionService.decryptIfEncrypted(source)
        val encrypted =
            if (supplied == null && encryptionService.isEncryptedWithCurrentKey(source)) {
                source
            } else {
                encryptionService.encrypt(plainText)
            }

        return ResolvedEncryptedValue(encrypted = encrypted, plainText = plainText)
    }

    private fun resolveConnection(
        incoming: String?,
        existing: String?,
        kind: ConnectionKind,
    ): ResolvedConnection {
        val value =
            resolveEncryptedValue(
                incoming = incoming,
                existing = existing,
                requiredMessage = "${kind.displayName} connection string is required on creation",
            )

        return ResolvedConnection(
            encrypted = value.encrypted,
            target = connectionTarget(value.plainText, kind),
        )
    }

    private fun connectionTarget(
        connectionString: String,
        kind: ConnectionKind,
    ): String {
        val uri = URI(connectionString)
        val host = requireNotNull(uri.host) { "${kind.displayName} host is required" }
        val path = uri.path.takeIf { it.isNotBlank() && it != "/" }.orEmpty()
        require(!kind.pathRequired || path.isNotEmpty()) {
            "${kind.displayName} database is required"
        }
        val port = if (uri.port == -1) kind.defaultPort else uri.port

        return "$host:$port$path"
    }

    internal fun mongoDbTarget(connectionString: String): String {
        val srv = connectionString.startsWith("mongodb+srv://")
        require(srv || connectionString.startsWith("mongodb://")) {
            "Connection string must start with mongodb:// or mongodb+srv://"
        }
        val rest = connectionString.substringAfter("://")
        val authority = rest.substringBefore('/').substringBefore('?')
        val hosts = authority.substringAfterLast('@')
        require(hosts.isNotBlank()) { "MongoDB host is required" }

        val withPorts =
            if (srv) {
                hosts
            } else {
                hosts.split(',').joinToString(",") { host ->
                    val hasPort = if (host.startsWith("[")) host.contains("]:") else host.contains(':')
                    if (hasPort) host else "$host:$MONGODB_DEFAULT_PORT"
                }
            }
        val database =
            rest
                .substringAfter(authority, "")
                .removePrefix("/")
                .substringBefore('?')

        return if (database.isBlank()) withPorts else "$withPorts/$database"
    }

    private enum class ConnectionKind(
        val displayName: String,
        val defaultPort: Int,
        val pathRequired: Boolean,
    ) {
        POSTGRESQL("PostgreSQL", 5432, true),
        SQL_SERVER("SQL Server", 1433, true),
        MYSQL("MySQL/MariaDB", 3306, true),
        ORACLE("Oracle", 1521, true),
        REDIS("Redis", 6379, false),
    }

    private companion object {
        const val MONGODB_DEFAULT_PORT = 27017
        val LEGACY_SCHEME = Regex("^https?://", RegexOption.IGNORE_CASE)
    }

    private data class ResolvedConnection(
        val encrypted: String,
        val target: String,
    )

    private data class ResolvedEncryptedValue(
        val encrypted: String,
        val plainText: String,
    )
}
