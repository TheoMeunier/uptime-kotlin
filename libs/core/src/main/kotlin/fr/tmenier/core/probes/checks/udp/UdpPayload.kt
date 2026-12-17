package fr.tmenier.core.probes.checks.udp

import fr.tmenier.databases.probes.model.UdpDataFormat

object UdpPayload {
    private val HEX_SEPARATORS = Regex("[\\s:]+")

    fun isValid(
        value: String,
        format: UdpDataFormat,
    ): Boolean =
        when (format) {
            UdpDataFormat.TEXT -> true
            UdpDataFormat.HEX -> digits(value).let { hex -> hex.length % 2 == 0 && hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' } }
        }

    fun decode(
        value: String,
        format: UdpDataFormat,
    ): ByteArray =
        when (format) {
            UdpDataFormat.TEXT -> value.toByteArray(Charsets.UTF_8)
            UdpDataFormat.HEX -> {
                require(isValid(value, format)) { "invalid hexadecimal data" }
                digits(value).chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            }
        }

    fun contains(
        data: ByteArray,
        expected: ByteArray,
    ): Boolean = (0..data.size - expected.size).any { start -> expected.indices.all { data[start + it] == expected[it] } }

    private fun digits(value: String): String = value.replace(HEX_SEPARATORS, "")
}
