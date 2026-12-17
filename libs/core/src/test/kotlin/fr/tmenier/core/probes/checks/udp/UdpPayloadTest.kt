package fr.tmenier.core.probes.checks.udp

import fr.tmenier.databases.probes.model.UdpDataFormat
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UdpPayloadTest {
    @Test
    fun `decodes text as UTF-8 and hexadecimal with separators`() {
        assertArrayEquals("é\n".toByteArray(), UdpPayload.decode("é\n", UdpDataFormat.TEXT))
        assertArrayEquals(byteArrayOf(0x1b, 0, -1), UdpPayload.decode(" 1b 00:FF\n", UdpDataFormat.HEX))
        assertArrayEquals(ByteArray(0), UdpPayload.decode("", UdpDataFormat.HEX))
    }

    @Test
    fun `accepts only complete hexadecimal bytes`() {
        assertTrue(UdpPayload.isValid("ff ff", UdpDataFormat.HEX))
        listOf("f", "ff f", "0x1b", "zz", "١١").forEach { assertFalse(UdpPayload.isValid(it, UdpDataFormat.HEX), it) }
    }

    @Test
    fun `finds a sequence of bytes anywhere in the data`() {
        val data = byteArrayOf(1, 2, 3, 4)

        assertTrue(UdpPayload.contains(data, byteArrayOf(1, 2)))
        assertTrue(UdpPayload.contains(data, byteArrayOf(3, 4)))
        assertTrue(UdpPayload.contains(data, ByteArray(0)))
        assertFalse(UdpPayload.contains(data, byteArrayOf(2, 4)))
        assertFalse(UdpPayload.contains(data, byteArrayOf(1, 2, 3, 4, 5)))
    }
}
