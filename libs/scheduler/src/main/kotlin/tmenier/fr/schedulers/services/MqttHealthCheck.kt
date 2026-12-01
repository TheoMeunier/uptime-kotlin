package tmenier.fr.schedulers.services

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.IOException
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.UUID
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
    private val sslCertificateService: SslCertificateService,
) : MqttHealthCheck {
    override fun check(
        content: ProbeContent.Mqtt,
        timeout: Duration,
    ): MqttCheckResult {
        val deadline = System.nanoTime() + timeout.toNanos()
        val clientId = content.clientId?.takeIf { it.isNotBlank() } ?: generatedClientId()

        return open(content, timeout).use { socket ->
            val session = MqttSession(socket, deadline, timeout)
            session.connect(clientId, content.username, content.password)

            val roundTripMs = content.topic?.takeIf { it.isNotBlank() }?.let { session.roundTrip(it) }
            session.disconnectQuietly()

            MqttCheckResult(clientId = clientId, roundTripMs = roundTripMs)
        }
    }

    private fun open(
        content: ProbeContent.Mqtt,
        timeout: Duration,
    ): Socket {
        val timeoutMs = timeout.toMillis().toInt().coerceAtLeast(1)
        val socket =
            if (content.tls) {
                val factory =
                    if (content.ignoreCertificateErrors) {
                        sslCertificateService.createInsecureSSLContext().socketFactory
                    } else {
                        SSLSocketFactory.getDefault() as SSLSocketFactory
                    }
                factory.createSocket()
            } else {
                Socket()
            }

        return try {
            socket.connect(InetSocketAddress(content.hostname, content.port), timeoutMs)
            socket.soTimeout = timeoutMs
            if (socket is SSLSocket) {
                if (!content.ignoreCertificateErrors) {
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

internal class MqttSession(
    private val socket: Socket,
    private val deadline: Long,
    private val timeout: Duration,
) {
    private val input = DataInputStream(socket.getInputStream().buffered())
    private val output = socket.getOutputStream()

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
        output.write(header)
        output.writeRemainingLength(body.size)
        output.write(body)
        output.flush()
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
        val remaining = Duration.ofNanos(deadline - System.nanoTime())
        if (remaining.toMillis() <= 0) throw timeoutWaiting(expected)
        socket.soTimeout = remaining.toMillis().toInt().coerceAtLeast(1)

        try {
            val header = input.read()
            if (header == -1) throw EOFException("broker closed the connection while waiting for $expected")
            val length = readRemainingLength()
            require(length <= MAX_PACKET_BYTES) { "packet of $length bytes is too large" }
            val body = ByteArray(length)
            input.readFully(body)
            return MqttPacket(header shr 4, header and 0x0F, body)
        } catch (_: SocketTimeoutException) {
            throw timeoutWaiting(expected)
        }
    }

    private fun timeoutWaiting(expected: String) = MqttTimeoutException("timed out after ${timeout.toSeconds()}s waiting for $expected")

    private fun readRemainingLength(): Int {
        var multiplier = 1
        var value = 0
        repeat(4) {
            val digit = input.read()
            if (digit == -1) throw EOFException("broker closed the connection")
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

private fun OutputStream.writeRemainingLength(length: Int) {
    var value = length
    do {
        var digit = value % 128
        value /= 128
        if (value > 0) digit = digit or 0x80
        write(digit)
    } while (value > 0)
}
