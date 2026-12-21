package fr.tmenier.api.probes.services

import com.fasterxml.jackson.databind.ObjectMapper
import fr.tmenier.api.probes.requests.OnCreate
import fr.tmenier.api.probes.requests.OnUpdate
import fr.tmenier.api.probes.requests.ValidProbeProtocolDockerContainerRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolDockerServiceRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolHttpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMongoDbRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMqttRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolMySqlRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolOracleRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPostgreSqlRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolRabbitMqRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolRedisRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSftpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSmtpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSnmpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolSqlServerRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolTcpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolUdpRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolWebSocketUpgradeRequest
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.HttpAuthenticationType
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.SftpAuthMethod
import fr.tmenier.databases.probes.model.SmtpSecurity
import fr.tmenier.databases.probes.model.SnmpAuthProtocol
import fr.tmenier.databases.probes.model.SnmpCondition
import fr.tmenier.databases.probes.model.SnmpPrivProtocol
import fr.tmenier.databases.probes.model.SnmpVersion
import fr.tmenier.databases.probes.model.UdpDataFormat
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.web.BadRequestException
import jakarta.validation.Validation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

class ResolveProbeContentServiceTest {
    private val encryptionService = EncryptionService("0123456789abcdef0123456789abcdef")
    private val service = ResolveProbeContentService(encryptionService)

    @Test
    fun `serializes SQL Server protocol with its API value`() {
        val objectMapper = ObjectMapper()

        assertEquals(
            "\"MICROSOFT SQL SERVER\"",
            objectMapper.writeValueAsString(ProbeProtocol.SQLSERVER),
        )
        assertEquals(
            ProbeProtocol.SQLSERVER,
            objectMapper.readValue("\"MICROSOFT SQL SERVER\"", ProbeProtocol::class.java),
        )
    }

    fun `serializes MySQL protocol with the MySQL MariaDB API value`() {
        val objectMapper = ObjectMapper()

        assertEquals("\"MYSQL / MARIADB\"", objectMapper.writeValueAsString(ProbeProtocol.MYSQL))
        assertEquals(
            ProbeProtocol.MYSQL,
            objectMapper.readValue("\"MYSQL / MARIADB\"", ProbeProtocol::class.java),
        )
    }

    @Test
    fun `resolves PostgreSQL connection string without credentials`() {
        val content =
            service.resolve(
                ValidProbeProtocolPostgreSqlRequest(
                    connectionString = "postgres://localhost:5432/application",
                    query = "SELECT 1",
                ),
            ) as ProbeContent.PostgreSql

        assertEquals("localhost:5432/application", content.host)
    }

    @Test
    fun `encrypts PostgreSQL connection string before persistence`() {
        val plainText = "postgres://monitor:secret@localhost:5432/application"

        val content =
            service.resolve(
                ValidProbeProtocolPostgreSqlRequest(
                    connectionString = plainText,
                    query = "SELECT 1",
                ),
            ) as ProbeContent.PostgreSql

        assertNotEquals(plainText, content.connectionString)
        assertEquals(plainText, encryptionService.decrypt(content.connectionString))
        assertEquals("localhost:5432/application", content.host)
    }

    @Test
    fun `preserves encrypted connection string when update leaves it blank`() {
        val plainText = "postgres://monitor:secret@localhost:5432/application"
        val encrypted = encryptionService.encrypt(plainText)
        val existingProbe =
            ProbeDTO(
                id = UUID.randomUUID(),
                name = "PostgreSQL",
                interval = 60,
                timeout = 5,
                retry = 1,
                intervalRetry = 10,
                enabled = true,
                protocol = ProbeProtocol.POSTGRESQL,
                description = null,
                lastRun = null,
                status = ProbeMonitorLogStatus.SUCCESS,
                content =
                    ProbeContent.PostgreSql(
                        connectionString = encrypted,
                        host = "localhost:5432/application",
                        query = "SELECT 1",
                    ),
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
            )

        val content =
            service.resolve(
                ValidProbeProtocolPostgreSqlRequest(
                    connectionString = "",
                    query = "SELECT current_timestamp",
                ),
                existingProbe,
            ) as ProbeContent.PostgreSql

        assertEquals(encrypted, content.connectionString)
        assertEquals("localhost:5432/application", content.host)
        assertEquals("SELECT current_timestamp", content.query)
    }

    @Test
    fun `requires a connection string on creation`() {
        val request =
            ValidProbeProtocolPostgreSqlRequest(
                connectionString = "",
                query = "SELECT 1",
            )
        val violations =
            Validation
                .buildDefaultValidatorFactory()
                .validator
                .validate(request, OnCreate::class.java)

        assertTrue(violations.any { it.propertyPath.toString() == "connectionString" })
    }

    @Test
    fun `allows a blank connection string on update to preserve the secret`() {
        val request =
            ValidProbeProtocolPostgreSqlRequest(
                connectionString = "",
                query = "SELECT 1",
            )
        val violations =
            Validation
                .buildDefaultValidatorFactory()
                .validator
                .validate(request, OnUpdate::class.java)

        assertFalse(violations.any { it.propertyPath.toString() == "connectionString" })
    }

    @Test
    fun `replaces the encrypted connection string when update supplies a new value`() {
        val previous = "postgres://old:secret@old-host:5432/application"
        val replacement = "postgres://new:secret@new-host:5433/replacement"
        val existingProbe =
            ProbeDTO(
                id = UUID.randomUUID(),
                name = "PostgreSQL",
                interval = 60,
                timeout = 5,
                retry = 1,
                intervalRetry = 10,
                enabled = true,
                protocol = ProbeProtocol.POSTGRESQL,
                description = null,
                lastRun = null,
                status = ProbeMonitorLogStatus.SUCCESS,
                content =
                    ProbeContent.PostgreSql(
                        connectionString = encryptionService.encrypt(previous),
                        host = "old-host:5432/application",
                        query = "SELECT 1",
                    ),
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
            )

        val content =
            service.resolve(
                ValidProbeProtocolPostgreSqlRequest(
                    connectionString = replacement,
                    query = "SELECT current_timestamp",
                ),
                existingProbe,
            ) as ProbeContent.PostgreSql

        assertEquals(replacement, encryptionService.decrypt(content.connectionString))
        assertEquals("new-host:5433/replacement", content.host)
    }

    @Test
    fun `resolves SQL Server connection string without credentials`() {
        val content =
            service.resolve(
                ValidProbeProtocolSqlServerRequest(
                    connectionString = "sqlserver://localhost/application",
                    query = "SELECT 1",
                ),
            ) as ProbeContent.SqlServer

        assertEquals("localhost:1433/application", content.host)
    }

    @Test
    fun `resolves MariaDB connection string without credentials`() {
        val content =
            service.resolve(
                ValidProbeProtocolMySqlRequest(
                    connectionString = "mariadb://localhost/application",
                    query = "SELECT 1",
                ),
            ) as ProbeContent.MySql

        assertEquals("localhost:3306/application", content.host)
    }

    @Test
    fun `resolves Redis connection string with its database`() {
        val content =
            service.resolve(
                ValidProbeProtocolRedisRequest(
                    connectionString = "redis://localhost/2",
                    command = "PING",
                ),
            ) as ProbeContent.Redis

        assertEquals("localhost:6379/2", content.host)
    }

    @Test
    fun `resolves MongoDB replica set target without credentials`() {
        val connectionString = "mongodb://monitor:s3cret@db1.example.com,db2.example.com:27018/app?replicaSet=rs0"
        val content =
            service.resolve(
                ValidProbeProtocolMongoDbRequest(
                    connectionString = connectionString,
                    command = "{\"ping\": 1}",
                ),
            ) as ProbeContent.MongoDb

        assertEquals("db1.example.com:27017,db2.example.com:27018/app", content.host)
        assertFalse(content.host.contains("s3cret"))
        assertNotEquals(connectionString, content.connectionString)
        assertEquals(connectionString, encryptionService.decryptIfEncrypted(content.connectionString))
    }

    @Test
    fun `resolves MongoDB SRV target without database`() {
        assertEquals("cluster0.example.net", service.mongoDbTarget("mongodb+srv://user:pwd@cluster0.example.net/?retryWrites=true"))
        assertEquals("localhost:27017", service.mongoDbTarget("mongodb://localhost"))
        assertEquals("[::1]:27017/app", service.mongoDbTarget("mongodb://[::1]/app"))
    }

    @Test
    fun `validates MongoDB command and connection string format`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        val invalid =
            ValidProbeProtocolMongoDbRequest(connectionString = "postgres://localhost/app", command = "ping")

        val fields = validator.validate(invalid, OnCreate::class.java).map { it.propertyPath.toString() }.toSet()
        assertTrue(fields.containsAll(setOf("connectionString", "command")))
    }

    @Test
    fun `resolves Oracle target without credentials and encrypts the connection string`() {
        val connectionString = "oracle://monitor:s3cret@db.example.com/FREEPDB1"
        val content =
            service.resolve(
                ValidProbeProtocolOracleRequest(connectionString = connectionString),
            ) as ProbeContent.Oracle

        assertEquals("db.example.com:1521/FREEPDB1", content.host)
        assertEquals(ProbeContent.Oracle.DEFAULT_ORACLE_QUERY, content.query)
        assertFalse(content.host.contains("s3cret"))
        assertNotEquals(connectionString, content.connectionString)
        assertEquals(connectionString, encryptionService.decryptIfEncrypted(content.connectionString))
    }

    @Test
    fun `validates Oracle connection string format`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        val invalid = ValidProbeProtocolOracleRequest(connectionString = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1")

        val fields = validator.validate(invalid, OnCreate::class.java).map { it.propertyPath.toString() }.toSet()
        assertTrue(fields.contains("connectionString"))
    }

    @Test
    fun `resolves WebSocket upgrade settings and drops a blank subprotocol`() {
        val content =
            service.resolve(
                ValidProbeProtocolWebSocketUpgradeRequest(
                    url = " wss://ws.example.com/socket ",
                    ignoreCertificateErrors = true,
                    subprotocol = "  ",
                ),
            ) as ProbeContent.WebSocketUpgrade

        assertEquals("wss://ws.example.com/socket", content.url)
        assertTrue(content.ignoreCertificateErrors)
        assertEquals(null, content.subprotocol)
    }

    @Test
    fun `validates WebSocket URL and subprotocol format`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        val valid = ValidProbeProtocolWebSocketUpgradeRequest(url = "ws://localhost:8080/ws", subprotocol = "graphql-ws")
        val invalid = ValidProbeProtocolWebSocketUpgradeRequest(url = "https://example.com", subprotocol = "chat, v2")

        assertTrue(validator.validate(valid).none { it.propertyPath.toString() in setOf("url", "subprotocol") })
        val fields = validator.validate(invalid).map { it.propertyPath.toString() }.toSet()
        assertTrue(fields.containsAll(setOf("url", "subprotocol")))
    }

    @Test
    fun `resolves Docker container settings`() {
        val content =
            service.resolve(
                ValidProbeProtocolDockerContainerRequest(containerName = " /web ", dockerHost = "tcp://docker-proxy:2375/"),
            ) as ProbeContent.DockerContainer

        assertEquals("web", content.containerName)
        assertEquals("tcp://docker-proxy:2375", content.dockerHost)
        assertEquals(
            ProbeContent.DockerContainer.DEFAULT_DOCKER_HOST,
            ValidProbeProtocolDockerContainerRequest(containerName = "web").dockerHost,
        )
    }

    @Test
    fun `validates Docker container name and host format`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        val valid = ValidProbeProtocolDockerContainerRequest(containerName = "3f2a9c1b7d0e", dockerHost = "unix:///var/run/docker.sock")
        val invalid = ValidProbeProtocolDockerContainerRequest(containerName = "my container", dockerHost = "ssh://user@host")

        assertTrue(validator.validate(valid).none { it.propertyPath.toString() in setOf("containerName", "dockerHost") })
        val fields = validator.validate(invalid).map { it.propertyPath.toString() }.toSet()
        assertTrue(fields.containsAll(setOf("containerName", "dockerHost")))
    }

    @Test
    fun `resolves Docker Swarm service settings`() {
        val content =
            service.resolve(
                ValidProbeProtocolDockerServiceRequest(serviceName = " web_api ", dockerHost = "tcp://swarm-manager:2375/", minAvailablePercent = 50),
            ) as ProbeContent.DockerService

        assertEquals("web_api", content.serviceName)
        assertEquals("tcp://swarm-manager:2375", content.dockerHost)
        assertEquals(50, content.minAvailablePercent)
        assertEquals(100, ValidProbeProtocolDockerServiceRequest(serviceName = "web").minAvailablePercent)
    }

    @Test
    fun `validates Docker Swarm service name, host and threshold`() {
        val validator = Validation.buildDefaultValidatorFactory().validator
        val checked = setOf("serviceName", "dockerHost", "minAvailablePercent")

        val valid = ValidProbeProtocolDockerServiceRequest(serviceName = "stack_web", dockerHost = "unix:///var/run/docker.sock")
        val invalid = ValidProbeProtocolDockerServiceRequest(serviceName = "my service", dockerHost = "ssh://host", minAvailablePercent = 0)

        assertTrue(validator.validate(valid).none { it.propertyPath.toString() in checked })
        val fields = validator.validate(invalid).map { it.propertyPath.toString() }.toSet()
        assertTrue(fields.containsAll(checked))
        assertTrue(
            validator.validate(ValidProbeProtocolDockerServiceRequest(serviceName = "web", minAvailablePercent = 101)).any {
                it.propertyPath.toString() == "minAvailablePercent"
            },
        )
    }

    @Test
    fun `resolves TCP host by trimming whitespace and a legacy scheme`() {
        val content =
            service.resolve(
                ValidProbeProtocolTcpRequest(url = "  https://minecraft.example.com ", tcpPort = 25565),
            ) as ProbeContent.Tcp

        assertEquals("minecraft.example.com", content.url)
        assertEquals(25565, content.tcpPort)
    }

    @Test
    fun `validates TCP host as hostname or IP address`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        listOf("minecraft.example.com", "192.168.1.10", "2001:db8::1", "[::1]", "localhost").forEach { host ->
            val violations = validator.validate(ValidProbeProtocolTcpRequest(url = host, tcpPort = 25565))
            assertTrue(violations.none { it.propertyPath.toString() == "url" }, host)
        }
        listOf("not a host", "256.1.1.1", "exa_mple.com").forEach { host ->
            val violations = validator.validate(ValidProbeProtocolTcpRequest(url = host, tcpPort = 25565))
            assertTrue(violations.any { it.propertyPath.toString() == "url" }, host)
        }
        val badPort = validator.validate(ValidProbeProtocolTcpRequest(url = "example.com", tcpPort = 70000))
        assertTrue(badPort.any { it.propertyPath.toString() == "tcpPort" })
    }

    @Test
    fun `resolves UDP settings and drops an expected response that is not checked`() {
        val request = ValidProbeProtocolUdpRequest(hostname = " [2001:db8::1] ", port = 27015, payload = "ping\n", expectedResponse = "pong")

        val content = service.resolve(request) as ProbeContent.Udp
        val silent = service.resolve(request.copy(payload = "", requireResponse = false)) as ProbeContent.Udp

        assertEquals("2001:db8::1", content.hostname)
        assertEquals(27015, content.port)
        assertEquals("ping\n", content.payload)
        assertEquals("pong", content.expectedResponse)
        assertEquals(null, silent.payload)
        assertEquals(null, silent.expectedResponse)
    }

    @Test
    fun `validates UDP host, port and hexadecimal data`() {
        val validator = Validation.buildDefaultValidatorFactory().validator
        val valid = ValidProbeProtocolUdpRequest(hostname = "example.com", port = 53, format = UdpDataFormat.HEX, payload = "1b 00:FF")

        fun invalidFields(request: ValidProbeProtocolUdpRequest) = validator.validate(request).map { it.propertyPath.toString() }

        val udpFields = setOf("hostname", "port", "payload", "payloadValid", "expectedResponse", "expectedResponseValid")
        assertTrue(invalidFields(valid).none { it in udpFields })
        assertTrue("hostname" in invalidFields(valid.copy(hostname = "not a host")))
        assertTrue("port" in invalidFields(valid.copy(port = 0)))
        assertTrue("payloadValid" in invalidFields(valid.copy(payload = "1b0")))
        assertTrue("expectedResponseValid" in invalidFields(valid.copy(expectedResponse = "xy")))
        assertTrue("payloadValid" !in invalidFields(valid.copy(format = UdpDataFormat.TEXT, payload = "1b0")))
    }

    @Test
    fun `resolves SMTP server settings`() {
        val content =
            service.resolve(
                ValidProbeProtocolSmtpRequest(
                    hostname = "smtp.example.com",
                    port = 587,
                    security = SmtpSecurity.STARTTLS,
                ),
            ) as ProbeContent.Smtp

        assertEquals("smtp.example.com", content.hostname)
        assertEquals(587, content.port)
        assertEquals(SmtpSecurity.STARTTLS, content.security)
    }

    @Test
    fun `resolves RabbitMQ management settings`() {
        val content =
            service.resolve(
                ValidProbeProtocolRabbitMqRequest(
                    managementNodes = "https://rabbitmq.example.com:15672",
                    username = "monitor",
                    password = "secret",
                ),
            ) as ProbeContent.RabbitMq

        assertEquals("https://rabbitmq.example.com:15672", content.managementNodes)
        assertEquals("monitor", content.username)
        assertNotEquals("secret", content.password)
        assertEquals("secret", encryptionService.decrypt(content.password))
    }

    @Test
    fun `preserves encrypted RabbitMQ password when update leaves it blank`() {
        val encrypted = encryptionService.encrypt("secret")
        val existingProbe =
            ProbeDTO(
                id = UUID.randomUUID(),
                name = "RabbitMQ",
                interval = 60,
                timeout = 5,
                retry = 1,
                intervalRetry = 10,
                enabled = true,
                protocol = ProbeProtocol.RABBITMQ,
                description = null,
                lastRun = null,
                status = ProbeMonitorLogStatus.SUCCESS,
                content =
                    ProbeContent.RabbitMq(
                        managementNodes = "https://rabbitmq.example.com:15672",
                        username = "monitor",
                        password = encrypted,
                    ),
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
            )

        val content =
            service.resolve(
                ValidProbeProtocolRabbitMqRequest(
                    managementNodes = "https://rabbitmq.example.com:15672",
                    username = "monitor",
                    password = "",
                ),
                existingProbe,
            ) as ProbeContent.RabbitMq

        assertEquals(encrypted, content.password)
    }

    @Test
    fun `resolves MQTT settings and encrypts the password`() {
        val content =
            service.resolve(
                ValidProbeProtocolMqttRequest(
                    url = " wss://broker.example.com:8084/mqtt ",
                    ignoreCertificateErrors = true,
                    username = " sensor ",
                    password = "s3cret",
                    clientId = " ",
                    topic = " uptime/health ",
                ),
            ) as ProbeContent.Mqtt

        assertEquals("wss://broker.example.com:8084/mqtt", content.url)
        assertTrue(content.ignoreCertificateErrors)
        assertEquals("sensor", content.username)
        assertEquals("s3cret", encryptionService.decrypt(requireNotNull(content.password)))
        assertEquals(null, content.clientId)
        assertEquals("uptime/health", content.topic)
    }

    @Test
    fun `drops the MQTT password without a username and ignores certificate errors only with TLS`() {
        val content =
            service.resolve(
                ValidProbeProtocolMqttRequest(
                    url = "mqtt://broker.example.com",
                    password = "orphan",
                    ignoreCertificateErrors = true,
                ),
            ) as ProbeContent.Mqtt

        assertEquals(null, content.username)
        assertEquals(null, content.password)
        assertFalse(content.ignoreCertificateErrors)
    }

    @Test
    fun `keeps the stored MQTT password only while the username is unchanged`() {
        val encrypted = encryptionService.encrypt("s3cret")
        val existingProbe =
            ProbeDTO(
                id = UUID.randomUUID(),
                name = "MQTT",
                interval = 60,
                timeout = 5,
                retry = 1,
                intervalRetry = 10,
                enabled = true,
                protocol = ProbeProtocol.MQTT,
                description = null,
                lastRun = null,
                status = ProbeMonitorLogStatus.SUCCESS,
                content = ProbeContent.Mqtt(url = "mqtt://broker.example.com", username = "sensor", password = encrypted),
                createdAt = Instant.now(),
                updatedAt = Instant.now(),
            )

        val kept =
            service.resolve(
                ValidProbeProtocolMqttRequest(url = "mqtt://broker.example.com", username = "sensor", password = ""),
                existingProbe,
            ) as ProbeContent.Mqtt
        val renamed =
            service.resolve(
                ValidProbeProtocolMqttRequest(url = "mqtt://broker.example.com", username = "other", password = ""),
                existingProbe,
            ) as ProbeContent.Mqtt

        assertEquals(encrypted, kept.password)
        assertEquals(null, renamed.password)
    }

    @Test
    fun `rejects MQTT topics with wildcards or a leading dollar`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        listOf("sensors/+/temp", "sensors/#", "\$SYS/broker").forEach { topic ->
            val fields =
                validator
                    .validate(ValidProbeProtocolMqttRequest(url = "mqtt://broker.example.com", topic = topic), OnCreate::class.java)
                    .map { it.propertyPath.toString() }
                    .toSet()
            assertTrue(fields.contains("topic"), topic)
        }
        val valid =
            validator
                .validate(ValidProbeProtocolMqttRequest(url = "mqtt://broker.example.com", topic = "uptime/health"), OnCreate::class.java)
                .map { it.propertyPath.toString() }
        assertFalse(valid.contains("topic"))
    }

    @Test
    fun `accepts the four MQTT URL schemes and rejects the others`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        fun urlErrors(url: String) =
            validator
                .validate(ValidProbeProtocolMqttRequest(url = url), OnCreate::class.java)
                .filter { it.propertyPath.toString() == "url" }

        listOf("mqtt://broker", "mqtts://broker:8883", "ws://10.0.0.5:9001", "WSS://broker/mqtt").forEach { url ->
            assertTrue(urlErrors(url).isEmpty(), url)
        }
        listOf("broker.example.com", "http://broker", "tcp://broker:1883", "mqtt://").forEach { url ->
            assertFalse(urlErrors(url).isEmpty(), url)
        }
        assertThrows<BadRequestException> {
            service.resolve(ValidProbeProtocolMqttRequest(url = "mqtt://broker:70000"))
        }
    }

    @Test
    fun `resolves SNMPv2c settings and encrypts the community`() {
        val content =
            service.resolve(
                ValidProbeProtocolSnmpRequest(
                    host = " switch.example.com ",
                    community = "public",
                    oid = " .1.3.6.1.2.1.1.3.0 ",
                    condition = SnmpCondition.GREATER_THAN,
                    expectedValue = " 0 ",
                    username = "ignored",
                    authProtocol = SnmpAuthProtocol.SHA256,
                    authPassword = "ignored-password",
                ),
            ) as ProbeContent.Snmp

        assertEquals("switch.example.com", content.host)
        assertEquals(161, content.port)
        assertEquals("1.3.6.1.2.1.1.3.0", content.oid)
        assertEquals("0", content.expectedValue)
        assertEquals("public", encryptionService.decrypt(requireNotNull(content.community)))
        assertEquals(null, content.username)
        assertEquals(SnmpAuthProtocol.NONE, content.authProtocol)
        assertEquals(null, content.authPassword)
    }

    @Test
    fun `resolves SNMPv3 settings, encrypts the passwords and keeps them for the same user`() {
        val request =
            ValidProbeProtocolSnmpRequest(
                host = "192.0.2.10",
                version = SnmpVersion.V3,
                community = "ignored",
                oid = "1.3.6.1.2.1.1.1.0",
                username = "monitor",
                authProtocol = SnmpAuthProtocol.SHA256,
                authPassword = "authpass123",
                privProtocol = SnmpPrivProtocol.AES128,
                privPassword = "privpass123",
            )
        val created = service.resolve(request) as ProbeContent.Snmp

        assertEquals(null, created.community)
        assertEquals("authpass123", encryptionService.decrypt(requireNotNull(created.authPassword)))
        assertEquals("privpass123", encryptionService.decrypt(requireNotNull(created.privPassword)))

        val existing = snmpProbe(created)
        val kept = service.resolve(request.copy(authPassword = "", privPassword = ""), existing) as ProbeContent.Snmp
        assertEquals(created.authPassword, kept.authPassword)
        assertEquals(created.privPassword, kept.privPassword)

        assertThrows<BadRequestException> {
            service.resolve(request.copy(username = "other", authPassword = "", privPassword = ""), existing)
        }
    }

    @Test
    fun `drops SNMPv3 encryption without authentication and requires a community in v2c`() {
        val content =
            service.resolve(
                ValidProbeProtocolSnmpRequest(
                    host = "192.0.2.10",
                    version = SnmpVersion.V3,
                    oid = "1.3.6.1.2.1.1.1.0",
                    username = "monitor",
                    privProtocol = SnmpPrivProtocol.AES128,
                    privPassword = "privpass123",
                ),
            ) as ProbeContent.Snmp

        assertEquals(SnmpPrivProtocol.NONE, content.privProtocol)
        assertEquals(null, content.privPassword)
        assertThrows<BadRequestException> {
            service.resolve(ValidProbeProtocolSnmpRequest(host = "192.0.2.10", oid = "1.3.6.1.2.1.1.1.0"))
        }
    }

    @Test
    fun `validates SNMP OIDs, conditions and SNMPv3 settings`() {
        val validator = Validation.buildDefaultValidatorFactory().validator

        fun violations(request: ValidProbeProtocolSnmpRequest) = validator.validate(request, OnCreate::class.java).map { it.propertyPath.toString() }.toSet()

        val valid = ValidProbeProtocolSnmpRequest(host = "192.0.2.10", community = "public", oid = "1.3.6.1.2.1.1.3.0")
        assertFalse(violations(valid).any { it.startsWith("oid") || it.endsWith("Valid") || it.endsWith("Present") })

        listOf("sysUpTime.0", "1.3.6..1", "4.1.2", "1").forEach { oid ->
            assertTrue(violations(valid.copy(oid = oid)).contains("oid"), oid)
        }
        assertTrue(violations(valid.copy(condition = SnmpCondition.EQUALS)).contains("expectedValuePresent"))
        assertTrue(violations(valid.copy(condition = SnmpCondition.GREATER_THAN, expectedValue = "up")).contains("expectedValueNumeric"))
        assertTrue(violations(valid.copy(version = SnmpVersion.V3)).contains("usernamePresent"))
        assertTrue(
            violations(
                valid.copy(version = SnmpVersion.V3, username = "monitor", privProtocol = SnmpPrivProtocol.AES128),
            ).contains("privacyAuthenticated"),
        )
        assertTrue(violations(valid.copy(authPassword = "short")).contains("passwordLengthValid"))
    }

    private fun snmpProbe(content: ProbeContent.Snmp) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "SNMP",
            interval = 60,
            timeout = 5,
            retry = 1,
            intervalRetry = 10,
            enabled = true,
            protocol = ProbeProtocol.SNMP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

    @Test
    fun `resolves SFTP password settings and encrypts the password`() {
        val content =
            service.resolve(
                sftpRequest(hostname = " [2001:db8::1] ", password = "s3cret", hostKeyFingerprint = " gKO/9b30K7ddenxn5kvnjS1aSN+vSRRx4Zh9rTnMzss= "),
            ) as ProbeContent.Sftp

        assertEquals("2001:db8::1", content.hostname)
        assertEquals("s3cret", encryptionService.decrypt(content.password))
        assertEquals("", content.privateKey)
        assertEquals("SHA256:gKO/9b30K7ddenxn5kvnjS1aSN+vSRRx4Zh9rTnMzss", content.hostKeyFingerprint)
        assertEquals("/backups", content.path)
    }

    @Test
    fun `requires the secret of the SFTP authentication method`() {
        assertThrows<BadRequestException> { service.resolve(sftpRequest(password = "")) }
        assertThrows<BadRequestException> {
            service.resolve(sftpRequest(authMethod = SftpAuthMethod.PRIVATE_KEY, password = "s3cret"))
        }
    }

    @Test
    fun `keeps stored SFTP key and passphrase when update leaves them blank`() {
        val existing = sftpProbe(authMethod = SftpAuthMethod.PRIVATE_KEY, privateKey = PRIVATE_KEY, passphrase = "phrase")

        val content =
            service.resolve(sftpRequest(authMethod = SftpAuthMethod.PRIVATE_KEY, password = ""), existing) as ProbeContent.Sftp

        assertEquals(PRIVATE_KEY, encryptionService.decrypt(content.privateKey))
        assertEquals("phrase", encryptionService.decrypt(content.privateKeyPassphrase))
        assertEquals("", content.password)
    }

    @Test
    fun `drops the stored passphrase when a new SFTP key is supplied without one`() {
        val existing = sftpProbe(authMethod = SftpAuthMethod.PRIVATE_KEY, privateKey = PRIVATE_KEY, passphrase = "phrase")
        val newKey = PRIVATE_KEY.replace("b3Blbn", "c3Rvcm")

        val content =
            service.resolve(
                sftpRequest(authMethod = SftpAuthMethod.PRIVATE_KEY, password = "", privateKey = newKey),
                existing,
            ) as ProbeContent.Sftp

        assertEquals(newKey.trim(), encryptionService.decrypt(content.privateKey))
        assertEquals("", content.privateKeyPassphrase)
    }

    @Test
    fun `does not reuse stored SFTP secrets after switching the authentication method`() {
        val existing = sftpProbe(authMethod = SftpAuthMethod.PASSWORD, password = "s3cret")

        assertThrows<BadRequestException> {
            service.resolve(sftpRequest(authMethod = SftpAuthMethod.PRIVATE_KEY, password = ""), existing)
        }
        val switched =
            service.resolve(
                sftpRequest(authMethod = SftpAuthMethod.PRIVATE_KEY, password = "", privateKey = PRIVATE_KEY),
                existing,
            ) as ProbeContent.Sftp
        assertEquals("", switched.password)
    }

    @Test
    fun `normalizes blank SFTP optional fields to null`() {
        val content = service.resolve(sftpRequest(hostKeyFingerprint = "  ", path = " ")) as ProbeContent.Sftp

        assertNull(content.hostKeyFingerprint)
        assertNull(content.path)
    }

    @Test
    fun `validates SFTP host, key and fingerprint format`() {
        val validator = Validation.buildDefaultValidatorFactory().validator
        val fields = setOf("hostname", "port", "privateKey", "hostKeyFingerprint", "path")

        val valid = sftpRequest(privateKey = PRIVATE_KEY, hostKeyFingerprint = "SHA256:gKO/9b30K7ddenxn5kvnjS1aSN+vSRRx4Zh9rTnMzss")
        val invalid =
            sftpRequest(
                hostname = "sftp://files.example.com",
                port = 70000,
                privateKey = "ssh-ed25519 AAAAC3Nza… public key pasted by mistake",
                hostKeyFingerprint = "MD5:16:27:ac:a5:76:28:2d:36:63:1b:56:4d:eb:df:a6:48",
                path = "/backups\nrm -rf /",
            )

        assertTrue(validator.validate(valid).none { it.propertyPath.toString() in fields })
        assertEquals(
            fields,
            validator
                .validate(invalid)
                .map { it.propertyPath.toString() }
                .filter { it in fields }
                .toSet(),
        )
    }

    private fun sftpRequest(
        hostname: String = "files.example.com",
        authMethod: SftpAuthMethod = SftpAuthMethod.PASSWORD,
        password: String = "s3cret",
        privateKey: String = "",
        hostKeyFingerprint: String? = null,
        path: String? = " /backups ",
        port: Int = 22,
    ) = ValidProbeProtocolSftpRequest(
        hostname = hostname,
        port = port,
        username = "backup",
        authMethod = authMethod,
        password = password,
        privateKey = privateKey,
        hostKeyFingerprint = hostKeyFingerprint,
        path = path,
    )

    private fun sftpProbe(
        authMethod: SftpAuthMethod,
        password: String = "",
        privateKey: String = "",
        passphrase: String = "",
    ) = ProbeDTO(
        id = UUID.randomUUID(),
        name = "SFTP",
        interval = 60,
        timeout = 5,
        retry = 1,
        intervalRetry = 10,
        enabled = true,
        protocol = ProbeProtocol.SFTP,
        description = null,
        lastRun = null,
        status = ProbeMonitorLogStatus.SUCCESS,
        content =
            ProbeContent.Sftp(
                hostname = "files.example.com",
                username = "backup",
                authMethod = authMethod,
                password = if (password.isEmpty()) "" else encryptionService.encrypt(password),
                privateKey = if (privateKey.isEmpty()) "" else encryptionService.encrypt(privateKey),
                privateKeyPassphrase = if (passphrase.isEmpty()) "" else encryptionService.encrypt(passphrase),
            ),
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )

    private fun httpRequest(
        headers: Map<String, String> = mapOf("Authorization" to "Bearer abc", "Accept" to "application/json"),
        body: String? = "{\"query\":\"secret\"}",
        authentication: ProbeContent.HttpAuthentication? =
            ProbeContent.HttpAuthentication(HttpAuthenticationType.BASIC, username = "monitor", password = "p4ss"),
        steps: List<ProbeContent.HttpStep> = emptyList(),
    ) = ValidProbeProtocolHttpRequest(
        url = "https://example.com/health?x=1",
        notificationCertificate = false,
        ignoreCertificateErrors = false,
        headers = headers,
        body = body,
        authentication = authentication,
        steps = steps,
    )

    private fun assertEncrypted(
        expected: String,
        stored: String?,
    ) {
        assertTrue(encryptionService.isEncryptedWithCurrentKey(stored!!), stored)
        assertEquals(expected, encryptionService.decrypt(stored))
    }

    @Test
    fun `encrypts the header values and credentials of an HTTP monitor but not its body`() {
        val content = service.resolve(httpRequest()) as ProbeContent.Http

        assertEquals(setOf("Authorization", "Accept"), content.headers.keys)
        assertEncrypted("Bearer abc", content.headers["Authorization"])
        assertEncrypted("application/json", content.headers["Accept"])
        assertEquals("{\"query\":\"secret\"}", content.body)
        assertEncrypted("p4ss", content.authentication?.password)
        assertEquals("monitor", content.authentication?.username)
        assertEquals("https://example.com/health?x=1", content.url)
    }

    @Test
    fun `encrypts the secrets of each HTTP step`() {
        val step =
            ProbeContent.HttpStep(
                name = "login",
                url = "https://example.com/login",
                headers = mapOf("X-Api-Key" to "key"),
                body = "user=me",
                authentication = ProbeContent.HttpAuthentication(HttpAuthenticationType.BEARER, token = "tok"),
            )

        val content = service.resolve(httpRequest(steps = listOf(step))) as ProbeContent.Http

        val stored = content.steps.single()
        assertEncrypted("key", stored.headers["X-Api-Key"])
        assertEquals("user=me", stored.body)
        assertEncrypted("tok", stored.authentication?.token)
        assertEquals("https://example.com/login", stored.url)
    }

    @Test
    fun `keeps HTTP secrets already encrypted with the current key and leaves empty values alone`() {
        val header = encryptionService.encrypt("Bearer abc")

        val content =
            service.resolve(httpRequest(headers = mapOf("Authorization" to header, "X-Empty" to ""), body = null, authentication = null))
                as ProbeContent.Http

        assertEquals(header, content.headers["Authorization"])
        assertEquals("", content.headers["X-Empty"])
        assertNull(content.body)
        assertNull(content.authentication)
    }

    @Test
    fun `refuses an HTTP secret encrypted with an unknown key`() {
        val foreign = EncryptionService("another-master-key-of-at-least-32-bytes").encrypt("Bearer abc")

        assertThrows<BadRequestException> { service.resolve(httpRequest(headers = mapOf("Authorization" to foreign))) }
    }

    private companion object {
        const val PRIVATE_KEY = "-----BEGIN OPENSSH PRIVATE KEY-----\nb3BlbnNzaC1rZXktdjEAAAAA\n-----END OPENSSH PRIVATE KEY-----"
    }
}
