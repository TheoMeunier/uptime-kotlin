package tmenier.fr.schedulers.services

import fr.tmenier.platform.http.HttpClientFactory
import fr.tmenier.platform.http.InsecureTls
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.utils.MqttUrl
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.http.HttpClient
import java.net.http.WebSocket
import java.net.http.WebSocketHandshakeException
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletionStage
import java.util.concurrent.ExecutionException
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

fun interface MqttHealthCheck {
    fun check(
        content: ProbeContent.Mqtt,
        timeout: Duration,
    ): MqttCheckResult
}

data class MqttCheckResult(
    val clientId: String,
    val roundTripMs: Long? = null,
)

class MqttTimeoutException(
    message: String,
) : IOException(message)

@ApplicationScoped
class SocketMqttHealthCheck(
    private val httpClientFactory: HttpClientFactory,
) : MqttHealthCheck {
    override fun check(
        content: ProbeContent.Mqtt,
        timeout: Duration,
    ): MqttCheckResult {
        val deadline = System.nanoTime() + timeout.toNanos()
        val url = MqttUrl.parse(content.url)
        val clientId = content.clientId?.takeIf { it.isNotBlank() } ?: generatedClientId()

        return open(url, content.ignoreCertificateErrors, timeout).use { transport ->
            val session = MqttSession(transport, deadline, timeout)
            session.connect(clientId, content.username, content.password)

            val roundTripMs = content.topic?.takeIf { it.isNotBlank() }?.let { session.roundTrip(it) }
            session.disconnectQuietly()

            MqttCheckResult(clientId = clientId, roundTripMs = roundTripMs)
        }
    }

    private fun open(
        url: MqttUrl,
        ignoreCertificateErrors: Boolean,
        timeout: Duration,
    ): MqttTransport =
        if (url.webSocket) {
            WebSocketMqttTransport.open(httpClientFactory, url, ignoreCertificateErrors, timeout)
        } else {
            SocketMqttTransport(openSocket(url, ignoreCertificateErrors, timeout))
        }

    private fun openSocket(
        url: MqttUrl,
        ignoreCertificateErrors: Boolean,
        timeout: Duration,
    ): Socket {
        val timeoutMs = timeout.toMillis().toInt().coerceAtLeast(1)
        val socket =
            if (url.tls) {
                val factory =
                    if (ignoreCertificateErrors) {
                        InsecureTls.sslContext().socketFactory
                    } else {
                        SSLSocketFactory.getDefault() as SSLSocketFactory
                    }
                factory.createSocket()
            } else {
                Socket()
            }

        return try {
            socket.connect(InetSocketAddress(url.host, url.port), timeoutMs)
            socket.soTimeout = timeoutMs
            if (socket is SSLSocket) {
                if (!ignoreCertificateErrors) {
                    socket.sslParameters =
                        socket.sslParameters.apply { endpointIdentificationAlgorithm = "HTTPS" }
                }
                socket.startHandshake()
            }
            socket
        } catch (error: Exception) {
            socket.close()
            throw error
        }
    }

    private fun generatedClientId(): String =
        CLIENT_ID_PREFIX +
            UUID
                .randomUUID()
                .toString()
                .replace("-", "")
                .take(CLIENT_ID_RANDOM_LENGTH)

    private companion object {
        const val CLIENT_ID_PREFIX = "uptime-kotlin-"
        const val CLIENT_ID_RANDOM_LENGTH = 8
    }
}

internal interface MqttTransport : Closeable {
    fun send(bytes: ByteArray)

    fun readByte(timeoutMs: Int): Int
}

internal class SocketMqttTransport(
    private val socket: Socket,
) : MqttTransport {
    private val input = socket.getInputStream().buffered()
    private val output = socket.getOutputStream()

    override fun send(bytes: ByteArray) {
        output.write(bytes)
        output.flush()
    }

    override fun readByte(timeoutMs: Int): Int {
        if (socket.soTimeout != timeoutMs) socket.soTimeout = timeoutMs
        return input.read()
    }

    override fun close() = socket.close()
}

internal class WebSocketMqttTransport private constructor(
    private val client: HttpClient,
    private val webSocket: WebSocket,
    private val frames: LinkedBlockingQueue<Any>,
    private val timeout: Duration,
) : MqttTransport {
    private var current = ByteArray(0)
    private var position = 0

    override fun send(bytes: ByteArray) {
        webSocket.sendBinary(ByteBuffer.wrap(bytes), true).get(timeout.toMillis(), TimeUnit.MILLISECONDS)
    }

    override fun readByte(timeoutMs: Int): Int {
        while (position >= current.size) {
            when (val frame = frames.poll(timeoutMs.toLong(), TimeUnit.MILLISECONDS)) {
                null -> throw SocketTimeoutException()
                is ByteArray -> {
                    current = frame
                    position = 0
                }
                is Throwable -> throw IOException(frame.describe(), frame)
                else -> {
                    frames.put(CLOSED)
                    return -1
                }
            }
        }
        return current[position++].toInt() and 0xFF
    }

    override fun close() {
        try {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "").get(CLOSE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        } catch (_: Exception) {
        } finally {
            webSocket.abort()
            client.close()
        }
    }

    private class Listener(
        private val frames: LinkedBlockingQueue<Any>,
    ) : WebSocket.Listener {
        private val pending = ByteArrayOutputStream()

        override fun onBinary(
            webSocket: WebSocket,
            data: ByteBuffer,
            last: Boolean,
        ): CompletionStage<*>? {
            val bytes = ByteArray(data.remaining()).also(data::get)
            pending.write(bytes)
            if (last) {
                frames.put(pending.toByteArray())
                pending.reset()
            }
            webSocket.request(1)
            return null
        }

        override fun onClose(
            webSocket: WebSocket,
            statusCode: Int,
            reason: String,
        ): CompletionStage<*>? {
            frames.put(CLOSED)
            return null
        }

        override fun onError(
            webSocket: WebSocket,
            error: Throwable,
        ) {
            frames.put(error)
        }
    }

    companion object {
        private val CLOSED = Any()
        private const val CLOSE_TIMEOUT_MS = 1_000L
        private const val SUBPROTOCOL = "mqtt"

        fun open(
            httpClientFactory: HttpClientFactory,
            url: MqttUrl,
            ignoreCertificateErrors: Boolean,
            timeout: Duration,
        ): WebSocketMqttTransport {
            val frames = LinkedBlockingQueue<Any>()
            val client = httpClientFactory.create(false, ignoreCertificateErrors, timeout)
            val future =
                client
                    .newWebSocketBuilder()
                    .subprotocols(SUBPROTOCOL)
                    .connectTimeout(timeout)
                    .buildAsync(url.webSocketUri(), Listener(frames))
            return try {
                val webSocket = future.get(timeout.toMillis(), TimeUnit.MILLISECONDS)
                WebSocketMqttTransport(client, webSocket, frames, timeout)
            } catch (error: Exception) {
                future.cancel(true)
                client.close()
                throw webSocketFailure(error, timeout)
            }
        }

        private fun webSocketFailure(
            error: Exception,
            timeout: Duration,
        ): Exception {
            val cause = if (error is ExecutionException && error.cause != null) error.cause!! else error
            return when (cause) {
                is WebSocketHandshakeException ->
                    IOException(
                        "server answered HTTP ${cause.response.statusCode()} instead of 101 Switching Protocols " +
                            "(check the WebSocket path of the URL)",
                    )
                is TimeoutException -> MqttTimeoutException("timed out after ${timeout.toSeconds()}s opening the WebSocket")
                is ConnectException -> IOException(cause.message ?: "connection refused", cause)
                is Exception -> cause
                else -> IOException(cause.describe(), cause)
            }
        }
    }
}

internal class MqttSession(
    private val transport: MqttTransport,
    private val deadline: Long,
    private val timeout: Duration,
) {
    private var expected = ""

    fun connect(
        clientId: String,
        username: String?,
        password: String?,
    ) {
        val user = username?.takeIf { it.isNotEmpty() }
        val pass = password?.takeIf { user != null }
        var flags = CLEAN_SESSION
        if (user != null) flags = flags or USERNAME_FLAG
        if (pass != null) flags = flags or PASSWORD_FLAG

        val body =
            ByteArrayOutputStream().apply {
                writeString("MQTT")
                write(PROTOCOL_LEVEL_311)
                write(flags)
                writeShort(KEEP_ALIVE_SECONDS)
                writeString(clientId)
                user?.let { writeString(it) }
                pass?.let { writeString(it) }
            }
        send(CONNECT, body.toByteArray())

        val packet = read("CONNACK")
        require(packet.type == CONNACK && packet.body.size >= 2) {
            "expected CONNACK, received ${packet.typeName()}"
        }
        val code = packet.body[1].toInt() and 0xFF
        if (code != 0) throw MqttRefusedException(code)
    }

    fun roundTrip(topic: String): Long {
        send(
            SUBSCRIBE or 0x02,
            ByteArrayOutputStream()
                .apply {
                    writeShort(SUBSCRIBE_PACKET_ID)
                    writeString(topic)
                    write(0)
                }.toByteArray(),
        )
        val suback = withAclHint(topic) { readUntil("SUBACK") { it.type == SUBACK } }
        require(suback.body.size >= 3) { "invalid SUBACK" }
        val granted = suback.body[2].toInt() and 0xFF
        require(granted != SUBACK_FAILURE) { "broker refused the subscription to \"$topic\" (check the ACLs)" }

        val payload = "uptime-kotlin ${UUID.randomUUID()}".toByteArray(StandardCharsets.UTF_8)
        val start = System.nanoTime()
        send(
            PUBLISH,
            ByteArrayOutputStream()
                .apply {
                    writeString(topic)
                    write(payload)
                }.toByteArray(),
        )

        try {
            withAclHint(topic) {
                readUntil("message on \"$topic\"") { it.type == PUBLISH_TYPE && it.publishPayload().contentEquals(payload) }
            }
        } catch (_: MqttTimeoutException) {
            throw MqttTimeoutException(
                "published message not received back on \"$topic\" within ${timeout.toSeconds()}s " +
                    "(check that this client may publish and subscribe to it)",
            )
        }
        return Duration.ofNanos(System.nanoTime() - start).toMillis()
    }

    private fun <T> withAclHint(
        topic: String,
        block: () -> T,
    ): T =
        try {
            block()
        } catch (error: EOFException) {
            throw EOFException("${error.message} (check that this client may publish and subscribe to \"$topic\")")
        }

    fun disconnectQuietly() {
        try {
            send(DISCONNECT, ByteArray(0))
        } catch (_: IOException) {
        }
    }

    private fun send(
        header: Int,
        body: ByteArray,
    ) {
        val packet =
            ByteArrayOutputStream(body.size + 5).apply {
                write(header)
                writeRemainingLength(body.size)
                write(body)
            }
        transport.send(packet.toByteArray())
    }

    private fun readUntil(
        expected: String,
        predicate: (MqttPacket) -> Boolean,
    ): MqttPacket {
        while (true) {
            val packet = read(expected)
            if (predicate(packet)) return packet
            if (packet.type == PUBLISH_TYPE) acknowledge(packet)
        }
    }

    private fun acknowledge(packet: MqttPacket) {
        val qos = (packet.flags shr 1) and 0x03
        if (qos == 0) return
        val packetId = packet.publishPacketId() ?: return
        val ack = if (qos == 1) PUBACK else PUBREC
        send(ack, byteArrayOf((packetId shr 8).toByte(), packetId.toByte()))
    }

    private fun read(expected: String): MqttPacket {
        this.expected = expected
        val header = nextByte()
        if (header == -1) throw EOFException("broker closed the connection while waiting for $expected")
        val length = readRemainingLength()
        require(length <= MAX_PACKET_BYTES) { "packet of $length bytes is too large" }
        val body = ByteArray(length)
        for (index in body.indices) {
            val value = nextByte()
            if (value == -1) throw EOFException("broker closed the connection while waiting for $expected")
            body[index] = value.toByte()
        }
        return MqttPacket(header shr 4, header and 0x0F, body)
    }

    private fun nextByte(): Int {
        val remainingMs = Duration.ofNanos(deadline - System.nanoTime()).toMillis()
        if (remainingMs <= 0) throw timeoutWaiting(expected)
        return try {
            transport.readByte(remainingMs.toInt())
        } catch (_: SocketTimeoutException) {
            throw timeoutWaiting(expected)
        }
    }

    private fun timeoutWaiting(expected: String) = MqttTimeoutException("timed out after ${timeout.toSeconds()}s waiting for $expected")

    private fun readRemainingLength(): Int {
        var multiplier = 1
        var value = 0
        repeat(4) {
            val digit = nextByte()
            if (digit == -1) throw EOFException("broker closed the connection while waiting for $expected")
            value += (digit and 0x7F) * multiplier
            if (digit and 0x80 == 0) return value
            multiplier *= 128
        }
        throw IOException("malformed remaining length")
    }

    private fun MqttPacket.publishTopicLength(): Int {
        require(body.size >= 2) { "invalid PUBLISH" }
        return ((body[0].toInt() and 0xFF) shl 8) or (body[1].toInt() and 0xFF)
    }

    private fun MqttPacket.publishPacketId(): Int? {
        val offset = 2 + publishTopicLength()
        if (body.size < offset + 2) return null
        return ((body[offset].toInt() and 0xFF) shl 8) or (body[offset + 1].toInt() and 0xFF)
    }

    private fun MqttPacket.publishPayload(): ByteArray {
        val qos = (flags shr 1) and 0x03
        val offset = 2 + publishTopicLength() + if (qos > 0) 2 else 0
        return if (offset <= body.size) body.copyOfRange(offset, body.size) else ByteArray(0)
    }

    internal companion object {
        const val CONNECT = 0x10
        const val CONNACK = 2
        const val PUBLISH = 0x30
        const val PUBLISH_TYPE = 3
        const val PUBACK = 0x40
        const val PUBREC = 0x50
        const val SUBSCRIBE = 0x80
        const val SUBACK = 9
        const val DISCONNECT = 0xE0
        const val SUBACK_FAILURE = 0x80

        const val PROTOCOL_LEVEL_311 = 4
        const val CLEAN_SESSION = 0x02
        const val PASSWORD_FLAG = 0x40
        const val USERNAME_FLAG = 0x80
        const val KEEP_ALIVE_SECONDS = 30
        const val SUBSCRIBE_PACKET_ID = 1
        const val MAX_PACKET_BYTES = 1 shl 20
    }
}

internal class MqttPacket(
    val type: Int,
    val flags: Int,
    val body: ByteArray,
) {
    fun typeName(): String = PACKET_NAMES.getOrElse(type) { "packet type $type" }

    private companion object {
        val PACKET_NAMES =
            listOf(
                "reserved",
                "CONNECT",
                "CONNACK",
                "PUBLISH",
                "PUBACK",
                "PUBREC",
                "PUBREL",
                "PUBCOMP",
                "SUBSCRIBE",
                "SUBACK",
                "UNSUBSCRIBE",
                "UNSUBACK",
                "PINGREQ",
                "PINGRESP",
                "DISCONNECT",
                "AUTH",
            )
    }
}

class MqttRefusedException(
    val returnCode: Int,
) : IOException("broker refused the connection: ${reason(returnCode)}") {
    private companion object {
        fun reason(code: Int): String =
            when (code) {
                1 -> "unacceptable protocol version (the broker does not accept MQTT 3.1.1)"
                2 -> "client identifier rejected"
                3 -> "server unavailable"
                4 -> "bad username or password"
                5 -> "not authorized"
                else -> "return code $code"
            }
    }
}

private fun ByteArrayOutputStream.writeShort(value: Int) {
    write((value shr 8) and 0xFF)
    write(value and 0xFF)
}

private fun ByteArrayOutputStream.writeString(value: String) {
    val bytes = value.toByteArray(StandardCharsets.UTF_8)
    require(bytes.size <= 0xFFFF) { "MQTT string too long" }
    writeShort(bytes.size)
    write(bytes)
}

private fun ByteArrayOutputStream.writeRemainingLength(length: Int) {
    var value = length
    do {
        var digit = value % 128
        value /= 128
        if (value > 0) digit = digit or 0x80
        write(digit)
    } while (value > 0)
}
