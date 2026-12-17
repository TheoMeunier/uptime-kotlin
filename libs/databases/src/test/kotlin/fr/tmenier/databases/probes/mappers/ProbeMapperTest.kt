package fr.tmenier.databases.probes.mappers

import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.entities.ProbePushStateEntity
import fr.tmenier.databases.probes.model.HttpAuthenticationType
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.HttpStatusCode
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.databases.probes.model.SmtpSecurity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ProbeMapperTest {
    @Test
    fun `new probe has an empty regions order instead of null`() {
        val entity =
            ProbeMapper.toEntity(
                StoreProbeDto(
                    id = UUID.randomUUID(),
                    name = "PostgreSQL monitor",
                    interval = 60,
                    timeout = 5,
                    intervalRetry = 60,
                    retry = 3,
                    protocol = ProbeProtocol.POSTGRESQL,
                    enabled = true,
                    description = null,
                    content =
                        ProbeContent.PostgreSql(
                            connectionString = "postgres://monitor:secret@localhost/application",
                            host = "localhost/application",
                            query = "SELECT 1",
                        ),
                ),
            )

        val regionsOrder = requireNotNull(entity.regionsOrder)
        assertTrue(regionsOrder.isArray)
        assertEquals(0, regionsOrder.size())
    }

    @Test
    fun `keeps the configured timeout on a new probe`() {
        val entity =
            ProbeMapper.toEntity(
                StoreProbeDto(
                    id = UUID.randomUUID(),
                    name = "Slow API",
                    interval = 60,
                    timeout = 30,
                    intervalRetry = 60,
                    retry = 3,
                    protocol = ProbeProtocol.SMTP,
                    enabled = true,
                    description = null,
                    content = ProbeContent.Smtp(hostname = "smtp.example.com", port = 587, security = SmtpSecurity.STARTTLS),
                ),
            )

        assertEquals(30, entity.timeout)
    }

    @Test
    fun `redacts encrypted connection string from probe responses`() {
        val entity =
            ProbeMapper
                .toEntity(
                    StoreProbeDto(
                        id = UUID.randomUUID(),
                        name = "PostgreSQL monitor",
                        interval = 60,
                        timeout = 5,
                        intervalRetry = 60,
                        retry = 3,
                        protocol = ProbeProtocol.POSTGRESQL,
                        enabled = true,
                        description = null,
                        content =
                            ProbeContent.PostgreSql(
                                connectionString = "enc:v1:sensitive",
                                host = "localhost/application",
                                query = "SELECT 1",
                            ),
                    ),
                ).apply {
                    createdAt = Instant.now()
                    updatedAt = Instant.now()
                }

        val content =
            ProbeMapper
                .toProbeWithNotificationsIdsDto(entity)
                .probe
                .content as ProbeContent.PostgreSql

        assertEquals("", content.connectionString)
        assertEquals("localhost/application", content.host)
    }

    @Test
    fun `can reveal connection string for probe edit responses`() {
        val entity =
            ProbeMapper
                .toEntity(
                    StoreProbeDto(
                        id = UUID.randomUUID(),
                        name = "PostgreSQL monitor",
                        interval = 60,
                        timeout = 5,
                        intervalRetry = 60,
                        retry = 3,
                        protocol = ProbeProtocol.POSTGRESQL,
                        enabled = true,
                        description = null,
                        content =
                            ProbeContent.PostgreSql(
                                connectionString = "enc:v1:sensitive",
                                host = "localhost/application",
                                query = "SELECT 1",
                            ),
                    ),
                ).apply {
                    createdAt = Instant.now()
                    updatedAt = Instant.now()
                }

        val content =
            ProbeMapper
                .toProbeWithNotificationsIdsDto(entity) { probeContent ->
                    ProbeContentMapper.revealSecrets(probeContent) { value -> value.replace("enc:v1:", "postgres://") }
                }.probe
                .content as ProbeContent.PostgreSql

        assertEquals("postgres://sensitive", content.connectionString)
        assertEquals("localhost/application", content.host)
    }

    @Test
    fun `redacts encrypted RabbitMQ password from probe responses`() {
        val content =
            ProbeContentMapper.redactSecrets(
                ProbeContent.RabbitMq(
                    managementNodes = "https://rabbitmq.example.com:15672",
                    username = "monitor",
                    password = "enc:v1:sensitive",
                ),
            ) as ProbeContent.RabbitMq

        assertEquals("", content.password)
        assertEquals("monitor", content.username)
    }

    @Test
    fun `redacts the MQTT password and describes the broker URL`() {
        val mqtt =
            ProbeContent.Mqtt(
                url = "mqtts://broker.example.com:8883",
                username = "sensor",
                password = "enc:v2:sensitive",
            )

        val redacted = ProbeContentMapper.redactSecrets(mqtt) as ProbeContent.Mqtt

        assertEquals("", redacted.password)
        assertEquals("sensor", redacted.username)
        assertEquals("mqtts://broker.example.com:8883", ProbeContentMapper.toUrl(mqtt))
        assertEquals(null, (ProbeContentMapper.redactSecrets(mqtt.copy(password = null)) as ProbeContent.Mqtt).password)
    }

    @Test
    fun `redacts SNMP secrets and describes the target`() {
        val snmp =
            ProbeContent.Snmp(
                host = "192.0.2.10",
                community = "enc:v2:community",
                oid = "1.3.6.1.2.1.1.3.0",
                authPassword = "enc:v2:auth",
                privPassword = "enc:v2:priv",
            )

        val redacted = ProbeContentMapper.redactSecrets(snmp) as ProbeContent.Snmp

        assertEquals("", redacted.community)
        assertEquals("", redacted.authPassword)
        assertEquals("", redacted.privPassword)
        assertEquals(null, (ProbeContentMapper.redactSecrets(snmp.copy(privPassword = null)) as ProbeContent.Snmp).privPassword)
        assertEquals("snmp://192.0.2.10:161/1.3.6.1.2.1.1.3.0", ProbeContentMapper.toUrl(snmp))
        assertEquals("snmp://[2001:db8::1]:161/1.3.6.1.2.1.1.3.0", ProbeContentMapper.toUrl(snmp.copy(host = "2001:db8::1")))
    }

    @Test
    fun `hides the UDP payload and describes the target`() {
        val udp = ProbeContent.Udp(hostname = "192.0.2.10", port = 27015, payload = "token=secret")

        assertEquals("", (ProbeContentMapper.redactSecrets(udp) as ProbeContent.Udp).payload)
        assertEquals(null, (ProbeContentMapper.redactSecrets(udp.copy(payload = null)) as ProbeContent.Udp).payload)
        assertEquals("udp://192.0.2.10:27015", ProbeContentMapper.toUrl(udp))
        assertEquals("udp://[2001:db8::1]:27015", ProbeContentMapper.toUrl(udp.copy(hostname = "2001:db8::1")))
    }

    @Test
    fun `redacts HTTP headers, body and credentials from probe responses`() {
        val content =
            ProbeContentMapper.redactSecrets(
                ProbeContent.Http(
                    url = "https://api.example.com/health",
                    notificationCertified = false,
                    ignoreCertificateErrors = false,
                    httpCodeAllowed = listOf(HttpStatusCode.SUCCESS),
                    method = HttpMethod.POST,
                    headers = mapOf("Authorization" to "Bearer SENTINEL_HEADER", "X-Custom" to "SENTINEL_CUSTOM"),
                    body = """{"apiKey":"SENTINEL_BODY"}""",
                    authentication =
                        ProbeContent.HttpAuthentication(
                            type = HttpAuthenticationType.BASIC,
                            username = "SENTINEL_USER",
                            password = "SENTINEL_PASSWORD",
                        ),
                    steps =
                        listOf(
                            ProbeContent.HttpStep(
                                name = "login",
                                url = "https://api.example.com/login",
                                headers = mapOf("Cookie" to "SENTINEL_STEP_HEADER"),
                                body = "SENTINEL_STEP_BODY",
                                authentication =
                                    ProbeContent.HttpAuthentication(
                                        type = HttpAuthenticationType.BEARER,
                                        token = "SENTINEL_STEP_TOKEN",
                                    ),
                            ),
                        ),
                ),
            ) as ProbeContent.Http

        assertFalse(content.toString().contains("SENTINEL"), "Secret leaked: $content")
        assertEquals(setOf("Authorization", "X-Custom"), content.headers.keys)
        assertTrue(content.headers.values.all { it == ProbeContentMapper.REDACTED })
        assertEquals(HttpAuthenticationType.BASIC, content.authentication?.type)
        assertEquals(
            HttpAuthenticationType.BEARER,
            content.steps
                .single()
                .authentication
                ?.type,
        )
        assertEquals("https://api.example.com/health", content.url)
        assertEquals(HttpMethod.POST, content.method)
    }

    @Test
    fun `only reveals the push token when asked to`() {
        val entity =
            ProbeMapper
                .toEntity(
                    StoreProbeDto(
                        id = UUID.randomUUID(),
                        name = "Nightly backup",
                        interval = 60,
                        timeout = 5,
                        intervalRetry = 60,
                        retry = 3,
                        protocol = ProbeProtocol.PUSH,
                        enabled = true,
                        description = null,
                        content = ProbeContent.Push(periodSeconds = 86_400, graceSeconds = 600),
                    ),
                ).apply {
                    createdAt = Instant.now()
                    updatedAt = Instant.now()
                }
        val push =
            ProbePushStateEntity().apply {
                probeId = entity.id
                token = "SENTINEL_PUSH_TOKEN"
                armedAt = Instant.now()
                pushCount = 3
            }

        val hidden = ProbeMapper.toShowDto(entity = entity, monitors = emptyList(), push = push).push
        val revealed = ProbeMapper.toShowDto(entity = entity, monitors = emptyList(), push = push, revealPushToken = true).push

        assertNull(hidden?.token)
        assertEquals(3L, hidden?.pushCount)
        assertEquals("SENTINEL_PUSH_TOKEN", revealed?.token)
    }

    @Test
    fun `redacts and reveals every SFTP secret`() {
        val stored =
            ProbeContent.Sftp(
                hostname = "files.example.com",
                username = "backup",
                authMethod = SftpAuthMethod.PRIVATE_KEY,
                privateKey = "enc:v1:key",
                privateKeyPassphrase = "enc:v1:passphrase",
            )

        val redacted = ProbeContentMapper.redactSecrets(stored) as ProbeContent.Sftp
        val revealed = ProbeContentMapper.revealSecrets(stored) { it.removePrefix("enc:v1:") } as ProbeContent.Sftp

        assertEquals(listOf("", "", ""), listOf(redacted.password, redacted.privateKey, redacted.privateKeyPassphrase))
        assertEquals("files.example.com", redacted.hostname)
        assertEquals(listOf("", "key", "passphrase"), listOf(revealed.password, revealed.privateKey, revealed.privateKeyPassphrase))
    }

    @Test
    fun `round-trips SFTP content through the entity JSON`() {
        val content =
            ProbeContent.Sftp(
                hostname = "files.example.com",
                port = 2222,
                username = "backup",
                password = "enc:v1:secret",
                hostKeyFingerprint = "SHA256:47DEQpj8HBSa+/TImW+5JCeuQeRkm5NMpJWZG3hSuFU",
                path = "/backups/latest.tar.gz",
            )

        val (json, protocol) = ProbeContentMapper.toEntity(content)
        val entity =
            ProbeEntity().apply {
                this.protocol = protocol
                this.content = json
            }

        assertEquals(ProbeProtocol.SFTP, protocol)
        assertEquals(content, ProbeContentMapper.toDto(entity))
    }

    @Test
    fun `shows SFTP monitors as an sftp URL without secrets`() {
        val base = ProbeContent.Sftp(hostname = "files.example.com", username = "backup", password = "enc:v1:secret")

        assertEquals("sftp://backup@files.example.com:22", ProbeContentMapper.toUrl(base))
        assertEquals(
            "sftp://backup@[2001:db8::1]:2222/srv/backups",
            ProbeContentMapper.toUrl(base.copy(hostname = "2001:db8::1", port = 2222, path = "/srv/backups")),
        )
        assertEquals("sftp://backup@files.example.com:22/~/backups", ProbeContentMapper.toUrl(base.copy(path = "backups")))
    }

    private fun encryptedHttp() =
        ProbeContent.Http(
            url = "https://api.example.com/health",
            notificationCertified = false,
            ignoreCertificateErrors = false,
            httpCodeAllowed = listOf(HttpStatusCode.OK),
            method = HttpMethod.POST,
            headers = mapOf("Authorization" to "enc:v1:Bearer header-secret", "X-Plain" to "plain-value"),
            body = "enc:v1:body-secret",
            authentication =
                ProbeContent.HttpAuthentication(
                    type = HttpAuthenticationType.BASIC,
                    username = "monitor",
                    password = "enc:v1:basic-secret",
                ),
            steps =
                listOf(
                    ProbeContent.HttpStep(
                        name = "login",
                        url = "https://api.example.com/login",
                        headers = mapOf("Cookie" to "enc:v1:step-header-secret"),
                        body = "enc:v1:step-body-secret",
                        authentication =
                            ProbeContent.HttpAuthentication(
                                type = HttpAuthenticationType.BEARER,
                                token = "enc:v1:step-token-secret",
                            ),
                    ),
                ),
        )

    @Test
    fun `reveals HTTP header values, body and credentials of the monitor and of every step`() {
        val revealed = ProbeContentMapper.revealSecrets(encryptedHttp()) { it.removePrefix("enc:v1:") } as ProbeContent.Http

        assertEquals(mapOf("Authorization" to "Bearer header-secret", "X-Plain" to "plain-value"), revealed.headers)
        assertEquals("body-secret", revealed.body)
        assertEquals("basic-secret", revealed.authentication?.password)
        val step = revealed.steps.single()
        assertEquals(mapOf("Cookie" to "step-header-secret"), step.headers)
        assertEquals("step-body-secret", step.body)
        assertEquals("step-token-secret", step.authentication?.token)
    }

    @Test
    fun `revealing HTTP secrets leaves the URL, header names and Basic username untouched`() {
        val stored = encryptedHttp()
        val seen = mutableListOf<String>()

        val revealed =
            ProbeContentMapper.revealSecrets(stored) {
                seen += it
                it.removePrefix("enc:v1:")
            } as ProbeContent.Http

        assertEquals(stored.url, revealed.url)
        assertEquals(stored.headers.keys, revealed.headers.keys)
        assertEquals("monitor", revealed.authentication?.username)
        assertEquals(stored.steps.single().url, revealed.steps.single().url)
        assertFalse(seen.any { it == "monitor" || it.startsWith("https://") }, "decrypted a non-secret field: $seen")
    }

    @Test
    fun `revealing an HTTP monitor without secrets changes nothing`() {
        val bare = encryptedHttp().copy(headers = emptyMap(), body = null, authentication = null, steps = emptyList())

        assertEquals(bare, ProbeContentMapper.revealSecrets(bare) { error("nothing to decrypt, got $it") })
    }
}
