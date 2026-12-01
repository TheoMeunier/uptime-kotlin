package tmenier.fr.schedulers.services

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.SnmpAuthProtocol
import tmenier.fr.common.enums.monitors.SnmpPrivProtocol
import tmenier.fr.common.enums.monitors.SnmpVersion
import java.io.IOException
import java.math.BigDecimal
import java.math.BigInteger
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.PortUnreachableException
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

fun interface SnmpClient {
    fun get(
        content: ProbeContent.Snmp,
        timeout: Duration,
    ): SnmpValue
}

data class SnmpValue(
    val type: String,
    val text: String,
    val number: BigDecimal?,
)

class SnmpException(
    message: String,
) : IOException(message)

class SnmpTimeoutException(
    message: String,
) : IOException(message)

@ApplicationScoped
class UdpSnmpClient : SnmpClient {
    private val random = SecureRandom()

    override fun get(
        content: ProbeContent.Snmp,
        timeout: Duration,
    ): SnmpValue {
        val deadline = System.nanoTime() + timeout.toNanos()
        DatagramSocket().use { socket ->
            socket.connect(InetSocketAddress(content.host, content.port))
            val exchange = UdpExchange(socket, deadline, timeout)
            val response =
                when (content.version) {
                    SnmpVersion.V1, SnmpVersion.V2C -> getCommunity(exchange, content)
                    SnmpVersion.V3 -> SnmpV3Session(exchange, content, random).get(content.oid)
                }
            return response.value(content.oid)
        }
    }

    private fun getCommunity(
        exchange: UdpExchange,
        content: ProbeContent.Snmp,
    ): SnmpPdu {
        val requestId = random.nextInt(Int.MAX_VALUE)
        val version = if (content.version == SnmpVersion.V1) 0L else 1L
        val community = content.community.orEmpty().toByteArray(StandardCharsets.UTF_8)
        val message =
            Ber.sequence(
                Ber.integer(version),
                Ber.octets(community),
                SnmpPdu.getRequest(requestId, listOf(content.oid)),
            )

        val raw =
            exchange.request(message, "response") { data ->
                val reader = BerReader(data).next(Ber.SEQUENCE).reader()
                reader.next(Ber.INTEGER)
                reader.next(Ber.OCTET_STRING)
                SnmpPdu.parse(reader.next()).takeIf { it.requestId == requestId.toLong() }
            }
        if (raw.errorStatus != 0L) throw SnmpException(raw.errorMessage(content.version))
        return raw
    }
}

internal class UdpExchange(
    private val socket: DatagramSocket,
    private val deadline: Long,
    private val timeout: Duration,
) {
    fun <T : Any> request(
        message: ByteArray,
        expected: String,
        match: (ByteArray) -> T?,
    ): T {
        val buffer = ByteArray(MAX_DATAGRAM)
        var nextSend = 0L
        while (true) {
            val now = System.nanoTime()
            if (now >= deadline) {
                throw SnmpTimeoutException("no $expected from the agent within ${timeout.toSeconds()}s (check the host, port, community or credentials)")
            }
            if (now >= nextSend) {
                socket.send(DatagramPacket(message, message.size))
                nextSend = now + RESEND_NANOS
            }
            socket.soTimeout = ((minOf(deadline, nextSend) - now) / 1_000_000).toInt().coerceAtLeast(1)
            try {
                val packet = DatagramPacket(buffer, buffer.size)
                socket.receive(packet)
                val data = buffer.copyOf(packet.length)
                runCatching { match(data) }.getOrNull()?.let { return it }
            } catch (_: SocketTimeoutException) {
            } catch (_: PortUnreachableException) {
                throw SnmpException("port unreachable: no SNMP agent is listening on this port")
            }
        }
    }

    private companion object {
        const val MAX_DATAGRAM = 65_535
        const val RESEND_NANOS = 1_000_000_000L
    }
}

internal class SnmpPdu(
    val type: Int,
    val requestId: Long,
    val errorStatus: Long,
    val errorIndex: Long,
    val varbinds: List<Pair<String, BerElement>>,
) {
    fun value(oid: String): SnmpValue {
        val element =
            varbinds.firstOrNull()?.second
                ?: throw SnmpException("the agent returned no value for $oid")
        return decodeValue(element, oid)
    }

    fun errorMessage(version: SnmpVersion): String {
        val name = ERROR_NAMES.getOrElse(errorStatus.toInt()) { "error $errorStatus" }
        val hint =
            when {
                errorStatus == 2L && version == SnmpVersion.V1 -> " (the OID does not exist on this agent)"
                errorStatus == 6L || errorStatus == 16L -> " (check the community or the user's access rights)"
                else -> ""
            }
        return "agent answered $name$hint"
    }

    companion object {
        private val ERROR_NAMES =
            listOf(
                "noError",
                "tooBig",
                "noSuchName",
                "badValue",
                "readOnly",
                "genErr",
                "noAccess",
                "wrongType",
                "wrongLength",
                "wrongEncoding",
                "wrongValue",
                "noCreation",
                "inconsistentValue",
                "resourceUnavailable",
                "commitFailed",
                "undoFailed",
                "authorizationError",
                "notWritable",
                "inconsistentName",
            )

        fun getRequest(
            requestId: Int,
            oids: List<String>,
        ): ByteArray =
            Ber.tlv(
                Ber.GET_REQUEST,
                Ber.concat(
                    Ber.integer(requestId.toLong()),
                    Ber.integer(0),
                    Ber.integer(0),
                    Ber.sequence(*oids.map { Ber.sequence(Ber.oid(it), Ber.nullValue()) }.toTypedArray()),
                ),
            )

        fun parse(element: BerElement): SnmpPdu {
            require(element.tag == Ber.RESPONSE || element.tag == Ber.REPORT) {
                "unexpected PDU type 0x%02x".format(element.tag)
            }
            val reader = element.reader()
            val requestId = reader.next().integer()
            val errorStatus = reader.next().integer()
            val errorIndex = reader.next().integer()
            val list = reader.next(Ber.SEQUENCE).reader()
            val varbinds = mutableListOf<Pair<String, BerElement>>()
            while (list.hasNext()) {
                val varbind = list.next(Ber.SEQUENCE).reader()
                val oid = Ber.decodeOid(varbind.next(Ber.OBJECT_IDENTIFIER).bytes())
                varbinds += oid to varbind.next()
            }
            return SnmpPdu(element.tag, requestId, errorStatus, errorIndex, varbinds)
        }

        fun decodeValue(
            element: BerElement,
            oid: String,
        ): SnmpValue {
            val bytes = element.bytes()
            return when (element.tag) {
                Ber.INTEGER -> BigInteger(bytes).let { SnmpValue("INTEGER", it.toString(), it.toBigDecimal()) }
                Ber.OCTET_STRING -> {
                    val text = printable(bytes) ?: bytes.joinToString(":") { "%02x".format(it) }
                    SnmpValue("STRING", text, text.trim().toBigDecimalOrNull())
                }
                Ber.NULL -> SnmpValue("NULL", "", null)
                Ber.OBJECT_IDENTIFIER -> SnmpValue("OID", Ber.decodeOid(bytes), null)
                Ber.IP_ADDRESS -> SnmpValue("IpAddress", bytes.joinToString(".") { (it.toInt() and 0xFF).toString() }, null)
                Ber.COUNTER32 -> unsigned("Counter32", bytes)
                Ber.GAUGE32 -> unsigned("Gauge32", bytes)
                Ber.TIMETICKS -> unsigned("TimeTicks", bytes)
                Ber.COUNTER64 -> unsigned("Counter64", bytes)
                Ber.OPAQUE -> SnmpValue("Opaque", bytes.joinToString(":") { "%02x".format(it) }, null)
                Ber.NO_SUCH_OBJECT -> throw SnmpException("no such object: $oid does not exist on this agent")
                Ber.NO_SUCH_INSTANCE -> throw SnmpException("no such instance: $oid does not exist on this agent (missing .0?)")
                Ber.END_OF_MIB_VIEW -> throw SnmpException("end of MIB view at $oid")
                else -> SnmpValue("tag 0x%02x".format(element.tag), bytes.joinToString(":") { "%02x".format(it) }, null)
            }
        }

        private fun unsigned(
            type: String,
            bytes: ByteArray,
        ): SnmpValue = BigInteger(1, bytes).let { SnmpValue(type, it.toString(), it.toBigDecimal()) }

        private fun printable(bytes: ByteArray): String? {
            val text =
                try {
                    StandardCharsets.UTF_8
                        .newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString()
                } catch (_: CharacterCodingException) {
                    return null
                }
            val trimmed = text.trimEnd('\u0000')
            return trimmed.takeIf { value -> value.none { it.isISOControl() && it !in "\t\r\n" } }
        }
    }
}

internal class SnmpV3Session(
    private val exchange: UdpExchange,
    private val content: ProbeContent.Snmp,
    private val random: SecureRandom,
) {
    private val auth = content.authProtocol
    private val priv = if (auth == SnmpAuthProtocol.NONE) SnmpPrivProtocol.NONE else content.privProtocol
    private val username = content.username.orEmpty().toByteArray(StandardCharsets.UTF_8)
    private var engineId = ByteArray(0)
    private var engineBoots = 0L
    private var engineTime = 0L
    private var authKey = ByteArray(0)
    private var privKey = ByteArray(0)

    fun get(oid: String): SnmpPdu {
        discover()
        authKey = if (auth == SnmpAuthProtocol.NONE) ByteArray(0) else Usm.localizedKey(auth, content.authPassword.orEmpty(), engineId)
        privKey = if (priv == SnmpPrivProtocol.NONE) ByteArray(0) else Usm.localizedKey(auth, content.privPassword.orEmpty(), engineId)

        repeat(2) { attempt ->
            val response = send(oid)
            if (response.type == Ber.RESPONSE) {
                if (response.errorStatus != 0L) throw SnmpException(response.errorMessage(SnmpVersion.V3))
                return response
            }
            val report = response.varbinds.firstOrNull()?.first
            if (report != NOT_IN_TIME_WINDOWS || attempt == 1) throw SnmpException(reportMessage(report))
        }
        throw SnmpException(reportMessage(null))
    }

    private fun discover() {
        val msgId = random.nextInt(Int.MAX_VALUE)
        val scoped = Ber.sequence(Ber.octets(ByteArray(0)), Ber.octets(ByteArray(0)), SnmpPdu.getRequest(msgId, emptyList()))
        val message = build(msgId, FLAG_REPORTABLE, ByteArray(0), ByteArray(0), 0, ByteArray(0), scoped)
        exchange.request(message, "engine discovery report") { data ->
            val parsed = parse(data).takeIf { it.msgId == msgId.toLong() } ?: return@request null
            require(parsed.engineId.isNotEmpty()) { "empty engine ID" }
            engineId = parsed.engineId
            engineBoots = parsed.engineBoots
            engineTime = parsed.engineTime
            parsed
        }
    }

    private fun send(oid: String): SnmpPdu {
        val msgId = random.nextInt(Int.MAX_VALUE)
        val scoped = Ber.sequence(Ber.octets(engineId), Ber.octets(ByteArray(0)), SnmpPdu.getRequest(msgId, listOf(oid)))
        var flags = FLAG_REPORTABLE
        if (auth != SnmpAuthProtocol.NONE) flags = flags or FLAG_AUTH
        var privParams = ByteArray(0)
        val msgData =
            if (priv == SnmpPrivProtocol.NONE) {
                scoped
            } else {
                flags = flags or FLAG_PRIV
                val encrypted = encrypt(scoped)
                privParams = encrypted.second
                Ber.octets(encrypted.first)
            }
        val message = build(msgId, flags, engineId, username, Usm.macLength(auth), privParams, msgData)
        if (auth != SnmpAuthProtocol.NONE) sign(message)

        val parsed =
            exchange.request(message, "response") { data ->
                parse(data).takeIf { it.msgId == msgId.toLong() }
            }
        if (parsed.engineId.isNotEmpty()) {
            engineBoots = parsed.engineBoots
            engineTime = parsed.engineTime
        }
        val authenticated = parsed.flags and FLAG_AUTH != 0
        if (authenticated) verify(parsed)
        val scopedPdu =
            if (parsed.flags and FLAG_PRIV != 0) {
                BerReader(decrypt(parsed.msgData.octets(), parsed)).next(Ber.SEQUENCE)
            } else {
                require(parsed.msgData.tag == Ber.SEQUENCE) { "unexpected encrypted response" }
                parsed.msgData
            }
        val reader = scopedPdu.reader()
        reader.next(Ber.OCTET_STRING)
        reader.next(Ber.OCTET_STRING)
        val pdu = SnmpPdu.parse(reader.next())
        if (pdu.type == Ber.RESPONSE && auth != SnmpAuthProtocol.NONE && !authenticated) {
            throw SnmpException("the agent answered without authentication")
        }
        return pdu
    }

    private fun build(
        msgId: Int,
        flags: Int,
        engine: ByteArray,
        user: ByteArray,
        macLength: Int,
        privParams: ByteArray,
        msgData: ByteArray,
    ): ByteArray {
        val global =
            Ber.sequence(Ber.integer(msgId.toLong()), Ber.integer(MAX_MESSAGE_SIZE), Ber.octets(byteArrayOf(flags.toByte())), Ber.integer(USM))
        val security =
            Ber.sequence(
                Ber.octets(engine),
                Ber.integer(engineBoots),
                Ber.integer(engineTime),
                Ber.octets(user),
                Ber.octets(ByteArray(macLength)),
                Ber.octets(privParams),
            )
        return Ber.sequence(Ber.integer(3), global, Ber.octets(security), msgData)
    }

    private fun sign(message: ByteArray) {
        val position = parse(message).authParams
        val mac = Usm.mac(auth, authKey, message)
        System.arraycopy(mac, 0, message, position.start, position.length)
    }

    private fun verify(parsed: ParsedMessage) {
        val received = parsed.authParams.bytes()
        val copy = parsed.raw.copyOf()
        copy.fill(0, parsed.authParams.start, parsed.authParams.end)
        val expected = Usm.mac(auth, authKey, copy)
        if (!MessageDigest.isEqual(received, expected)) {
            throw SnmpException("the response failed authentication (check the authentication protocol and password)")
        }
    }

    private fun encrypt(scoped: ByteArray): Pair<ByteArray, ByteArray> =
        when (priv) {
            SnmpPrivProtocol.DES -> {
                val salt =
                    ByteBuffer
                        .allocate(8)
                        .putInt(engineBoots.toInt())
                        .putInt(random.nextInt())
                        .array()
                val padded = scoped.copyOf((scoped.size + 7) / 8 * 8)
                desCipher(Cipher.ENCRYPT_MODE, salt).doFinal(padded) to salt
            }
            SnmpPrivProtocol.AES128 -> {
                val salt = ByteArray(8).also(random::nextBytes)
                aesCipher(Cipher.ENCRYPT_MODE, engineBoots, engineTime, salt).doFinal(scoped) to salt
            }
            SnmpPrivProtocol.NONE -> scoped to ByteArray(0)
        }

    private fun decrypt(
        encrypted: ByteArray,
        parsed: ParsedMessage,
    ): ByteArray =
        try {
            when (priv) {
                SnmpPrivProtocol.DES -> {
                    require(encrypted.size % 8 == 0) { "invalid DES payload" }
                    desCipher(Cipher.DECRYPT_MODE, parsed.privParams).doFinal(encrypted)
                }
                SnmpPrivProtocol.AES128 -> aesCipher(Cipher.DECRYPT_MODE, parsed.engineBoots, parsed.engineTime, parsed.privParams).doFinal(encrypted)
                SnmpPrivProtocol.NONE -> throw SnmpException("the agent sent an encrypted response without privacy configured")
            }
        } catch (error: SnmpException) {
            throw error
        } catch (_: Exception) {
            throw SnmpException("could not decrypt the response (check the privacy protocol and password)")
        }

    private fun desCipher(
        mode: Int,
        salt: ByteArray,
    ): Cipher {
        require(salt.size == 8) { "invalid DES salt" }
        val iv = ByteArray(8) { (privKey[8 + it].toInt() xor salt[it].toInt()).toByte() }
        return Cipher.getInstance("DES/CBC/NoPadding").apply {
            init(mode, SecretKeySpec(privKey.copyOf(8), "DES"), IvParameterSpec(iv))
        }
    }

    private fun aesCipher(
        mode: Int,
        boots: Long,
        time: Long,
        salt: ByteArray,
    ): Cipher {
        require(salt.size == 8) { "invalid AES salt" }
        val iv =
            ByteBuffer
                .allocate(16)
                .putInt(boots.toInt())
                .putInt(time.toInt())
                .put(salt)
                .array()
        return Cipher.getInstance("AES/CFB/NoPadding").apply {
            init(mode, SecretKeySpec(privKey.copyOf(16), "AES"), IvParameterSpec(iv))
        }
    }

    private fun parse(data: ByteArray): ParsedMessage {
        val message = BerReader(data).next(Ber.SEQUENCE).reader()
        require(message.next().integer() == 3L) { "not an SNMPv3 message" }
        val global = message.next(Ber.SEQUENCE).reader()
        val msgId = global.next().integer()
        global.next()
        val flags =
            global
                .next()
                .octets()
                .firstOrNull()
                ?.toInt()
                ?.and(0xFF) ?: 0
        val security =
            message
                .next(Ber.OCTET_STRING)
                .reader()
                .next(Ber.SEQUENCE)
                .reader()
        val engine = security.next().octets()
        val boots = security.next().integer()
        val time = security.next().integer()
        security.next(Ber.OCTET_STRING)
        val authParams = security.next(Ber.OCTET_STRING)
        val privParams = security.next().octets()
        val msgData = message.next()
        return ParsedMessage(data, msgId, flags, engine, boots, time, authParams, privParams, msgData)
    }

    private fun reportMessage(oid: String?): String =
        when (oid) {
            UNSUPPORTED_SEC_LEVELS -> "the agent does not accept this security level for this user (check the authentication and privacy protocols)"
            NOT_IN_TIME_WINDOWS -> "the agent rejected the request as outside its time window"
            UNKNOWN_USER_NAMES -> "unknown SNMPv3 user"
            UNKNOWN_ENGINE_IDS -> "the agent rejected its own engine ID"
            WRONG_DIGESTS -> "wrong authentication password or protocol"
            DECRYPTION_ERRORS -> "wrong privacy password or protocol"
            null -> "the agent answered with an empty report"
            else -> "the agent answered with report $oid"
        }

    private class ParsedMessage(
        val raw: ByteArray,
        val msgId: Long,
        val flags: Int,
        val engineId: ByteArray,
        val engineBoots: Long,
        val engineTime: Long,
        val authParams: BerElement,
        val privParams: ByteArray,
        val msgData: BerElement,
    )

    private companion object {
        const val FLAG_AUTH = 0x01
        const val FLAG_PRIV = 0x02
        const val FLAG_REPORTABLE = 0x04
        const val MAX_MESSAGE_SIZE = 65_507L
        const val USM = 3L
        const val UNSUPPORTED_SEC_LEVELS = "1.3.6.1.6.3.15.1.1.1.0"
        const val NOT_IN_TIME_WINDOWS = "1.3.6.1.6.3.15.1.1.2.0"
        const val UNKNOWN_USER_NAMES = "1.3.6.1.6.3.15.1.1.3.0"
        const val UNKNOWN_ENGINE_IDS = "1.3.6.1.6.3.15.1.1.4.0"
        const val WRONG_DIGESTS = "1.3.6.1.6.3.15.1.1.5.0"
        const val DECRYPTION_ERRORS = "1.3.6.1.6.3.15.1.1.6.0"
    }
}

internal object Usm {
    private const val PASSWORD_BUFFER_BYTES = 1_048_576

    fun macLength(protocol: SnmpAuthProtocol): Int =
        when (protocol) {
            SnmpAuthProtocol.NONE -> 0
            SnmpAuthProtocol.MD5, SnmpAuthProtocol.SHA1 -> 12
            SnmpAuthProtocol.SHA224 -> 16
            SnmpAuthProtocol.SHA256 -> 24
            SnmpAuthProtocol.SHA384 -> 32
            SnmpAuthProtocol.SHA512 -> 48
        }

    fun localizedKey(
        protocol: SnmpAuthProtocol,
        password: String,
        engineId: ByteArray,
    ): ByteArray {
        val passwordBytes = password.toByteArray(StandardCharsets.UTF_8)
        require(passwordBytes.isNotEmpty()) { "SNMPv3 password is empty" }
        val digest = MessageDigest.getInstance(digestName(protocol))
        val chunk = ByteArray(64 * passwordBytes.size) { passwordBytes[it % passwordBytes.size] }
        var remaining = PASSWORD_BUFFER_BYTES
        var offset = 0
        while (remaining > 0) {
            val count = minOf(remaining, 64)
            digest.update(chunk, offset, count)
            offset = (offset + count) % passwordBytes.size
            remaining -= count
        }
        val key = digest.digest()
        digest.update(key)
        digest.update(engineId)
        digest.update(key)
        return digest.digest()
    }

    fun mac(
        protocol: SnmpAuthProtocol,
        key: ByteArray,
        message: ByteArray,
    ): ByteArray {
        val algorithm = "Hmac" + digestName(protocol).replace("-", "")
        val mac = Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(key, algorithm))
        return mac.doFinal(message).copyOf(macLength(protocol))
    }

    private fun digestName(protocol: SnmpAuthProtocol): String =
        when (protocol) {
            SnmpAuthProtocol.MD5 -> "MD5"
            SnmpAuthProtocol.SHA1 -> "SHA-1"
            SnmpAuthProtocol.SHA224 -> "SHA-224"
            SnmpAuthProtocol.SHA256 -> "SHA-256"
            SnmpAuthProtocol.SHA384 -> "SHA-384"
            SnmpAuthProtocol.SHA512 -> "SHA-512"
            SnmpAuthProtocol.NONE -> throw IllegalArgumentException("no authentication protocol")
        }
}
