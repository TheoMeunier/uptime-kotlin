package fr.tmenier.databases.probes.mappers

import com.fasterxml.jackson.databind.JsonNode
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.platform.json.Json

object ProbeContentMapper {
    private val objectMapper = Json.mapper

    fun toDto(probe: ProbeEntity): ProbeContent = objectMapper.treeToValue(probe.content, probe.protocol.contentClass)

    fun toEntity(content: ProbeContent): Pair<JsonNode, ProbeProtocol> = objectMapper.valueToTree<JsonNode>(content) to ProbeProtocol.of(content)

    fun redactSecrets(content: ProbeContent): ProbeContent =
        when (content) {
            is ProbeContent.PostgreSql -> content.copy(connectionString = "")
            is ProbeContent.SqlServer -> content.copy(connectionString = "")
            is ProbeContent.MySql -> content.copy(connectionString = "")
            is ProbeContent.Redis -> content.copy(connectionString = "")
            is ProbeContent.MongoDb -> content.copy(connectionString = "")
            is ProbeContent.Oracle -> content.copy(connectionString = "")
            is ProbeContent.RabbitMq -> content.copy(password = "")
            is ProbeContent.Mqtt -> content.copy(password = content.password?.let { "" })
            is ProbeContent.Sftp -> content.copy(password = "", privateKey = "", privateKeyPassphrase = "")
            is ProbeContent.Snmp ->
                content.copy(
                    community = content.community?.let { "" },
                    authPassword = content.authPassword?.let { "" },
                    privPassword = content.privPassword?.let { "" },
                )
            is ProbeContent.Udp -> content.copy(payload = content.payload?.let { "" })
            is ProbeContent.Http ->
                content.copy(
                    headers = redactHeaders(content.headers),
                    body = null,
                    authentication = redactAuthentication(content.authentication),
                    steps =
                        content.steps.map { step ->
                            step.copy(
                                headers = redactHeaders(step.headers),
                                body = null,
                                authentication = redactAuthentication(step.authentication),
                            )
                        },
                )
            is ProbeContent.Dns,
            is ProbeContent.Tcp,
            is ProbeContent.Ping,
            is ProbeContent.WebSocketUpgrade,
            is ProbeContent.DockerContainer,
            is ProbeContent.DockerService,
            is ProbeContent.Smtp,
            is ProbeContent.Kafka,
            is ProbeContent.Push,
            -> content
        }

    private fun redactHeaders(headers: Map<String, String>): Map<String, String> = headers.mapValues { REDACTED }

    private fun redactAuthentication(authentication: ProbeContent.HttpAuthentication?): ProbeContent.HttpAuthentication? =
        authentication?.let { ProbeContent.HttpAuthentication(type = it.type) }

    const val REDACTED = "\u2022\u2022\u2022\u2022"

    fun revealSecrets(
        content: ProbeContent,
        decrypt: (String) -> String,
    ): ProbeContent =
        when (content) {
            is ProbeContent.PostgreSql -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.SqlServer -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.MySql -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.Redis -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.MongoDb -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.Oracle -> content.copy(connectionString = decrypt(content.connectionString))
            is ProbeContent.RabbitMq -> content.copy(password = decrypt(content.password))
            is ProbeContent.Mqtt -> content.copy(password = content.password?.let(decrypt))
            is ProbeContent.Sftp ->
                content.copy(
                    password = decrypt(content.password),
                    privateKey = decrypt(content.privateKey),
                    privateKeyPassphrase = decrypt(content.privateKeyPassphrase),
                )
            is ProbeContent.Snmp ->
                content.copy(
                    community = content.community?.let(decrypt),
                    authPassword = content.authPassword?.let(decrypt),
                    privPassword = content.privPassword?.let(decrypt),
                )
            is ProbeContent.Http -> mapHttpSecrets(content, decrypt)
            is ProbeContent.Dns,
            is ProbeContent.Tcp,
            is ProbeContent.Udp,
            is ProbeContent.Ping,
            is ProbeContent.WebSocketUpgrade,
            is ProbeContent.DockerContainer,
            is ProbeContent.DockerService,
            is ProbeContent.Smtp,
            is ProbeContent.Kafka,
            is ProbeContent.Push,
            -> content
        }

    fun encryptSecrets(
        content: ProbeContent,
        encrypt: (String) -> String,
    ): ProbeContent =
        when (content) {
            is ProbeContent.Http ->
                content.copy(
                    headers = content.headers.mapValues { (_, value) -> encrypt(value) },
                    authentication = content.authentication?.let { mapAuthentication(it, encrypt) },
                    steps =
                        content.steps.map { step ->
                            step.copy(
                                headers = step.headers.mapValues { (_, value) -> encrypt(value) },
                                authentication = step.authentication?.let { mapAuthentication(it, encrypt) },
                            )
                        },
                )
            else -> content
        }

    private fun mapHttpSecrets(
        content: ProbeContent.Http,
        transform: (String) -> String,
    ): ProbeContent.Http =
        content.copy(
            headers = content.headers.mapValues { (_, value) -> transform(value) },
            body = content.body?.let(transform),
            authentication = content.authentication?.let { mapAuthentication(it, transform) },
            steps =
                content.steps.map { step ->
                    step.copy(
                        headers = step.headers.mapValues { (_, value) -> transform(value) },
                        body = step.body?.let(transform),
                        authentication = step.authentication?.let { mapAuthentication(it, transform) },
                    )
                },
        )

    private fun mapAuthentication(
        authentication: ProbeContent.HttpAuthentication,
        transform: (String) -> String,
    ): ProbeContent.HttpAuthentication =
        authentication.copy(
            password = authentication.password?.let(transform),
            token = authentication.token?.let(transform),
        )

    fun toUrl(content: ProbeContent): String =
        when (content) {
            is ProbeContent.Http -> content.url
            is ProbeContent.WebSocketUpgrade -> content.url
            is ProbeContent.DockerContainer -> "${content.containerName} (${content.dockerHost})"
            is ProbeContent.DockerService -> "${content.serviceName} (${content.dockerHost})"
            is ProbeContent.Dns -> content.hostname
            is ProbeContent.Tcp -> "${content.url}:${content.tcpPort}"
            is ProbeContent.Udp -> {
                val host = if (':' in content.hostname) "[${content.hostname}]" else content.hostname
                "udp://$host:${content.port}"
            }
            is ProbeContent.Ping -> content.ip
            is ProbeContent.PostgreSql -> content.host
            is ProbeContent.SqlServer -> content.host
            is ProbeContent.MySql -> content.host
            is ProbeContent.Redis -> content.host
            is ProbeContent.MongoDb -> content.host
            is ProbeContent.Oracle -> content.host
            is ProbeContent.Smtp -> "${content.hostname}:${content.port}"
            is ProbeContent.Push -> "Push heartbeat"
            is ProbeContent.Kafka -> content.brokers
            is ProbeContent.RabbitMq -> content.managementNodes
            is ProbeContent.Mqtt -> content.url
            is ProbeContent.Sftp -> sftpUrl(content)
            is ProbeContent.Snmp -> {
                val host = if (content.host.contains(':')) "[${content.host}]" else content.host
                "snmp://$host:${content.port}/${content.oid}"
            }
        }

    internal fun sftpUrl(content: ProbeContent.Sftp): String {
        val host = if (':' in content.hostname) "[${content.hostname}]" else content.hostname
        val path =
            content.path
                ?.takeIf(String::isNotBlank)
                ?.let { if (it.startsWith("/")) it else "/~/$it" }
                .orEmpty()
        return "sftp://${content.username}@$host:${content.port}$path"
    }
}
