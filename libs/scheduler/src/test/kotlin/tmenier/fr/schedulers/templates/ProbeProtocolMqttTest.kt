package tmenier.fr.schedulers.templates

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.encryption.EncryptionService
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.DefaultProbeHttpClientFactory
import tmenier.fr.schedulers.services.SocketMqttHealthCheck
import tmenier.fr.schedulers.services.SslCertificateService
import java.io.DataInputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class ProbeProtocolMqttTest {
    private val encryptionService = EncryptionService("a-brand-new-master-key-of-32-bytes!")
    private val sslCertificateService = SslCertificateService()
    private val executor =
        ProbeProtocolMqtt(
            SocketMqttHealthCheck(sslCertificateService, DefaultProbeHttpClientFactory(sslCertificateService)),
            encryptionService,
        )
    private val servers = mutableListOf<ServerSocket>()

    @AfterEach
    fun closeServers() = servers.forEach { it.close() }

    @Test
    fun `succeeds when the broker accepts an anonymous connection`() {
        val connects = CopyOnWriteArrayList<Connect>()
        val port =
            broker(
                onConnect = {
                    connects += it
                    0
                },
            )

        val result = executor.execute(probe(), content(port), true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertTrue(result.message.startsWith("MQTT broker accepted the connection as \"uptime-kotlin-"), result.message)
        val connect = connects.single()
        assertEquals(null, connect.username)
        assertEquals(null, connect.password)
        assertTrue(connect.clientId.length <= 23, connect.clientId)
    }

    @Test
    fun `sends the decrypted credentials and the configured client ID`() {
        val connects = CopyOnWriteArrayList<Connect>()
        val port =
            broker(
                onConnect = {
                    connects += it
                    0
                },
            )

        val result =
            executor.execute(
                probe(),
                content(
                    port,
                    username = "sensor",
                    password = encryptionService.encrypt("s3cret"),
                    clientId = "uptime-probe",
                ),
                true,
            )

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertEquals(Connect("uptime-probe", "sensor", "s3cret"), connects.single())
    }

    @Test
    fun `explains a refused connection`() {
        val port = broker(onConnect = { 4 })

        val result = executor.execute(probe(), content(port, username = "sensor", password = "wrong"), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("bad username or password"), result.message)
    }

    @Test
    fun `receives its own message back on the topic, skipping a retained one`() {
        val port = broker(onConnect = { 0 }, retained = "old value".toByteArray(), echo = true)

        val result = executor.execute(probe(), content(port, topic = "uptime/health"), true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertTrue(result.message.contains("message received back on \"uptime/health\""), result.message)
    }

    @Test
    fun `fails when the subscription is refused`() {
        val port = broker(onConnect = { 0 }, subackCode = 0x80)

        val result = executor.execute(probe(), content(port, topic = "uptime/health"), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("refused the subscription"), result.message)
    }

    @Test
    fun `returns warning when the message never comes back and a retry remains`() {
        val port = broker(onConnect = { 0 }, echo = false)

        val result = executor.execute(probe(timeout = 1), content(port, topic = "uptime/health"), false)

        assertEquals(ProbeMonitorLogStatus.WARNING, result.status)
        assertTrue(result.message.contains("not received back on \"uptime/health\" within 1s"), result.message)
    }

    @Test
    fun `times out when the broker never answers CONNECT`() {
        val port =
            broker(
                onConnect = {
                    Thread.sleep(3_000)
                    0
                },
            )

        val result = executor.execute(probe(timeout = 1), content(port), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("waiting for CONNACK"), result.message)
    }

    @Test
    fun `fails when nothing listens on the port`() {
        val port = ServerSocket(0).use { it.localPort }

        val result = executor.execute(probe(), content(port), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.startsWith("MQTT check failed"), result.message)
    }

    @Test
    fun `explains a WebSocket URL with the wrong path`() {
        val server = ServerSocket(0)
        servers += server
        thread(isDaemon = true) {
            runCatching {
                server.accept().use { socket ->
                    val reader = socket.getInputStream().bufferedReader(Charsets.ISO_8859_1)
                    generateSequence { reader.readLine() }.takeWhile { it.isNotEmpty() }.count()
                    socket.getOutputStream().write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n".toByteArray())
                    socket.getOutputStream().flush()
                    runCatching { socket.getInputStream().readAllBytes() }
                }
            }
        }

        val result = executor.execute(probe(), ProbeContent.Mqtt(url = "ws://127.0.0.1:${server.localPort}/wrong"), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("HTTP 404 instead of 101"), result.message)
    }

    private data class Connect(
        val clientId: String,
        val username: String?,
        val password: String?,
    )

    private fun broker(
        onConnect: (Connect) -> Int,
        retained: ByteArray? = null,
        echo: Boolean = true,
        subackCode: Int = 0,
    ): Int {
        val server = ServerSocket(0)
        servers += server
        thread(isDaemon = true) {
            runCatching {
                server.accept().use { socket -> serve(socket, onConnect, retained, echo, subackCode) }
            }
        }
        return server.localPort
    }

    private fun serve(
        socket: Socket,
        onConnect: (Connect) -> Int,
        retained: ByteArray?,
        echo: Boolean,
        subackCode: Int,
    ) {
        val input = DataInputStream(socket.getInputStream())
        val output = socket.getOutputStream()
        while (true) {
            val header = input.read()
            if (header == -1) return
            val body = ByteArray(readLength(input)).also(input::readFully)
            when (header shr 4) {
                1 -> {
                    val code = onConnect(parseConnect(body))
                    output.packet(0x20, byteArrayOf(0, code.toByte()))
                    if (code != 0) return
                }
                8 -> {
                    val topicLength = ((body[2].toInt() and 0xFF) shl 8) or (body[3].toInt() and 0xFF)
                    val topic = body.copyOfRange(4, 4 + topicLength)
                    output.packet(0x90, byteArrayOf(body[0], body[1], subackCode.toByte()))
                    retained?.let { output.packet(0x31, mqttString(topic) + it) }
                }
                3 -> if (echo) output.packet(0x30, body)
                14 -> return
            }
        }
    }

    private fun parseConnect(body: ByteArray): Connect {
        var offset = 6
        assertEquals(4, body[offset].toInt(), "MQTT 3.1.1 protocol level")
        val flags = body[offset + 1].toInt() and 0xFF
        offset += 4

        fun next(): String {
            val length = ((body[offset].toInt() and 0xFF) shl 8) or (body[offset + 1].toInt() and 0xFF)
            return String(body, offset + 2, length).also { offset += 2 + length }
        }
        val clientId = next()
        val username = if (flags and 0x80 != 0) next() else null
        val password = if (flags and 0x40 != 0) next() else null
        return Connect(clientId, username, password)
    }

    private fun readLength(input: DataInputStream): Int {
        var multiplier = 1
        var value = 0
        while (true) {
            val digit = input.read()
            value += (digit and 0x7F) * multiplier
            if (digit and 0x80 == 0) return value
            multiplier *= 128
        }
    }

    private fun mqttString(bytes: ByteArray) = byteArrayOf((bytes.size shr 8).toByte(), bytes.size.toByte()) + bytes

    private fun OutputStream.packet(
        header: Int,
        body: ByteArray,
    ) {
        require(body.size < 128)
        write(header)
        write(body.size)
        write(body)
        flush()
    }

    private fun content(
        port: Int,
        username: String? = null,
        password: String? = null,
        clientId: String? = null,
        topic: String? = null,
    ) = ProbeContent.Mqtt(
        url = "mqtt://127.0.0.1:$port",
        username = username,
        password = password,
        clientId = clientId,
        topic = topic,
    )

    private fun probe(timeout: Int = 5) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "MQTT test",
            interval = 60,
            timeout = timeout,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.MQTT,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = ProbeContent.Mqtt(url = "mqtt://localhost"),
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
