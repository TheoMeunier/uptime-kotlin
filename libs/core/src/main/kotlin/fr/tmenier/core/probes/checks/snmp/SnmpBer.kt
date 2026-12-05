package fr.tmenier.core.probes.checks.snmp

import java.io.ByteArrayOutputStream
import java.math.BigInteger

internal object Ber {
    const val INTEGER = 0x02
    const val OCTET_STRING = 0x04
    const val NULL = 0x05
    const val OBJECT_IDENTIFIER = 0x06
    const val SEQUENCE = 0x30
    const val IP_ADDRESS = 0x40
    const val COUNTER32 = 0x41
    const val GAUGE32 = 0x42
    const val TIMETICKS = 0x43
    const val OPAQUE = 0x44
    const val COUNTER64 = 0x46
    const val NO_SUCH_OBJECT = 0x80
    const val NO_SUCH_INSTANCE = 0x81
    const val END_OF_MIB_VIEW = 0x82
    const val GET_REQUEST = 0xA0
    const val RESPONSE = 0xA2
    const val REPORT = 0xA8

    fun tlv(
        tag: Int,
        value: ByteArray,
    ): ByteArray = byteArrayOf(tag.toByte()) + length(value.size) + value

    fun sequence(vararg parts: ByteArray): ByteArray = tlv(SEQUENCE, concat(*parts))

    fun integer(value: Long): ByteArray = tlv(INTEGER, BigInteger.valueOf(value).toByteArray())

    fun octets(value: ByteArray): ByteArray = tlv(OCTET_STRING, value)

    fun nullValue(): ByteArray = byteArrayOf(NULL.toByte(), 0)

    fun oid(text: String): ByteArray = tlv(OBJECT_IDENTIFIER, encodeOid(parseOid(text)))

    fun concat(vararg parts: ByteArray): ByteArray = ByteArrayOutputStream(parts.sumOf { it.size }).apply { parts.forEach(::write) }.toByteArray()

    fun parseOid(text: String): List<Long> {
        val arcs =
            text
                .trim()
                .removePrefix(".")
                .split('.')
                .map { arc ->
                    require(arc.isNotEmpty() && arc.all(Char::isDigit) && arc.length <= 10) { "Invalid OID: $text" }
                    arc.toLong()
                }
        require(arcs.size >= 2) { "OID must have at least two arcs: $text" }
        require(arcs[0] <= 2 && (arcs[0] == 2L || arcs[1] < 40)) { "Invalid OID: $text" }
        require(arcs.all { it <= 0xFFFFFFFFL }) { "Invalid OID: $text" }
        return arcs
    }

    fun decodeOid(bytes: ByteArray): String {
        require(bytes.isNotEmpty()) { "empty OID" }
        val values = mutableListOf<Long>()
        var current = 0L
        bytes.forEach { byte ->
            current = (current shl 7) or (byte.toLong() and 0x7F)
            if (byte.toInt() and 0x80 == 0) {
                values += current
                current = 0
            }
        }
        val first = values.first()
        val head =
            when {
                first < 40 -> listOf(0L, first)
                first < 80 -> listOf(1L, first - 40)
                else -> listOf(2L, first - 80)
            }
        return (head + values.drop(1)).joinToString(".")
    }

    private fun encodeOid(arcs: List<Long>): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(base128(arcs[0] * 40 + arcs[1]))
        arcs.drop(2).forEach { out.write(base128(it)) }
        return out.toByteArray()
    }

    private fun base128(value: Long): ByteArray {
        if (value == 0L) return byteArrayOf(0)
        val groups = ArrayDeque<Int>()
        var remaining = value
        while (remaining > 0) {
            groups.addFirst((remaining and 0x7F).toInt())
            remaining = remaining shr 7
        }
        return ByteArray(groups.size) { index ->
            val group = groups[index]
            (if (index < groups.size - 1) group or 0x80 else group).toByte()
        }
    }

    private fun length(size: Int): ByteArray {
        if (size < 0x80) return byteArrayOf(size.toByte())
        val bytes =
            BigInteger
                .valueOf(size.toLong())
                .toByteArray()
                .dropWhile { it == 0.toByte() }
                .toByteArray()
        return byteArrayOf((0x80 or bytes.size).toByte()) + bytes
    }
}

internal class BerElement(
    val data: ByteArray,
    val tag: Int,
    val start: Int,
    val length: Int,
) {
    val end: Int get() = start + length

    fun bytes(): ByteArray = data.copyOfRange(start, end)

    fun reader(): BerReader = BerReader(data, start, end)

    fun integer(): Long {
        require(tag == Ber.INTEGER) { "expected INTEGER, got tag 0x%02x".format(tag) }
        require(length in 1..9) { "invalid INTEGER" }
        return BigInteger(bytes()).toLong()
    }

    fun octets(): ByteArray {
        require(tag == Ber.OCTET_STRING) { "expected OCTET STRING, got tag 0x%02x".format(tag) }
        return bytes()
    }
}

internal class BerReader(
    private val data: ByteArray,
    private var position: Int,
    private val end: Int,
) {
    constructor(data: ByteArray) : this(data, 0, data.size)

    fun hasNext(): Boolean = position < end

    fun next(): BerElement {
        require(position + 2 <= end) { "truncated BER element" }
        val tag = data[position++].toInt() and 0xFF
        val length = readLength()
        require(length >= 0 && position + length <= end) { "truncated BER element" }
        val element = BerElement(data, tag, position, length)
        position += length
        return element
    }

    fun next(expectedTag: Int): BerElement {
        val element = next()
        require(element.tag == expectedTag) { "expected tag 0x%02x, got 0x%02x".format(expectedTag, element.tag) }
        return element
    }

    private fun readLength(): Int {
        val first = data[position++].toInt() and 0xFF
        if (first < 0x80) return first
        val count = first and 0x7F
        require(count in 1..3 && position + count <= end) { "unsupported BER length" }
        var length = 0
        repeat(count) { length = (length shl 8) or (data[position++].toInt() and 0xFF) }
        return length
    }
}
