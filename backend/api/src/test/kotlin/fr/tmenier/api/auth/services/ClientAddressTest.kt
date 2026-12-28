package fr.tmenier.api.auth.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ClientAddressTest {
    @Test
    fun `headers sent from a public address are ignored`() {
        assertEquals("203.0.113.7", resolve("203.0.113.7", forwardedFor = "198.51.100.1", realIp = "198.51.100.2"))
        assertEquals("2001:db8::7", resolve("2001:db8::7", forwardedFor = "198.51.100.1"))
    }

    @Test
    fun `a private or local proxy gives the client address`() {
        listOf("127.0.0.1", "10.0.0.2", "172.18.0.3", "192.168.1.2", "169.254.1.1", "::1", "fe80::1", "fd00::2", "::ffff:172.18.0.3").forEach { proxy ->
            assertEquals("203.0.113.7", resolve(proxy, forwardedFor = "203.0.113.7"), proxy)
        }
    }

    @Test
    fun `an address added by the client before the real one is ignored`() {
        assertEquals("203.0.113.7", resolve("172.18.0.3", forwardedFor = "198.51.100.1, 203.0.113.7"))
    }

    @Test
    fun `private proxies at the end of the chain are skipped`() {
        assertEquals("203.0.113.7", resolve("172.18.0.3", forwardedFor = "203.0.113.7, 10.0.0.1"))
    }

    @Test
    fun `a client on the local network keeps its private address`() {
        assertEquals("192.168.1.20", resolve("172.18.0.3", forwardedFor = "192.168.1.20"))
    }

    @Test
    fun `X-Real-IP is only used without a usable X-Forwarded-For`() {
        assertEquals("203.0.113.7", resolve("172.18.0.3", realIp = "203.0.113.7"))
        assertEquals("203.0.113.7", resolve("172.18.0.3", forwardedFor = "203.0.113.7", realIp = "198.51.100.1"))
    }

    @Test
    fun `values that are not ip addresses are ignored`() {
        assertEquals("203.0.113.7", resolve("172.18.0.3", forwardedFor = "203.0.113.7, unknown, <script>, "))
        assertEquals("172.18.0.3", resolve("172.18.0.3", forwardedFor = "example.com"))
    }

    @Test
    fun `without a header the address of the connection is kept`() {
        assertEquals("172.18.0.3", resolve("172.18.0.3"))
        assertNull(resolve(null, forwardedFor = "203.0.113.7"))
    }

    private fun resolve(
        peer: String?,
        forwardedFor: String? = null,
        realIp: String? = null,
    ) = ClientAddress.resolve(peer, forwardedFor, realIp)
}
