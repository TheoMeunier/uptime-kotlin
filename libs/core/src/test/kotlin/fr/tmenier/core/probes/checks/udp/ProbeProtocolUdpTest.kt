package fr.tmenier.core.probes.checks.udp

import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.UdpDataFormat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class ProbeProtocolUdpTest {
    private val executor = ProbeProtocolUdp()
    private val servers = mutableListOf<DatagramSocket>()
    private val received = CopyOnWriteArrayList<ByteArray>()

    @AfterEach
    fun closeServers() = servers.forEach { it.close() }

    @Test
    fun `succeeds when the service answers`() {
        val content = content(server { "pong".toByteArray() }, payload = "ping")

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertTrue(result.message.startsWith("UDP response of 4 bytes in "), result.message)
        assertEquals("ping", received.single().toString(Charsets.UTF_8))
    }

    @Test
    fun `checks the response in hexadecimal`() {
        val port = server { byteArrayOf(-1, -1, 0x49, 0x11) }
        val matching = content(port, payload = "ff ff 54", format = UdpDataFormat.HEX, expected = "FF:49")
        val other = matching.copy(expectedResponse = "41")

        val success = executor.execute(probe(matching), matching, true)
        val failure = executor.execute(probe(other), other, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, success.status, success.message)
        assertEquals(listOf<Byte>(-1, -1, 0x54), received.first().toList())
        assertEquals(ProbeMonitorLogStatus.FAILURE, failure.status)
        assertEquals("UDP response does not contain \"41\": received \"ff ff 49 11\"", failure.message)
    }

    @Test
    fun `fails when the response does not contain the expected text`() {
        val content = content(server { "maintenance".toByteArray() }, payload = "status", expected = "ok")

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals("UDP response does not contain \"ok\": received \"maintenance\"", result.message)
    }

    @Test
    fun `fails on silence when a response is required`() {
        val content = content(server { null }, payload = "ping")

        val retried = executor.execute(probe(content), content, false)
        val last = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.WARNING, retried.status)
        assertEquals(ProbeMonitorLogStatus.FAILURE, last.status)
        assertEquals("UDP check failed: no response within 1s", last.message)
    }

    @Test
    fun `accepts silence when no response is required, without counting the wait`() {
        val content = content(server { null }, requireResponse = false)

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertEquals("UDP datagram sent, no response and port not reported closed", result.message)
        assertTrue(result.responseTime < 900, "${result.responseTime}ms")
    }

    @Test
    fun `sends a null byte when there is no payload`() {
        val content = content(server { "pong".toByteArray() })

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertEquals(listOf<Byte>(0), received.single().toList())
    }

    @Test
    fun `fails on a closed port even when no response is required`() {
        val port = DatagramSocket(0, InetAddress.getLoopbackAddress()).use { it.localPort }
        val content = content(port, requireResponse = false)

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status, result.message)
        assertEquals("UDP check failed: port unreachable, nothing is listening on port $port", result.message)
    }

    @Test
    fun `fails on an unknown host`() {
        val content = content(9, requireResponse = false).copy(hostname = "unknown.invalid")

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals("UDP check failed: unknown host unknown.invalid", result.message)
    }

    private fun server(answer: (ByteArray) -> ByteArray?): Int {
        val socket = DatagramSocket(0, InetAddress.getLoopbackAddress()).also(servers::add)
        thread(isDaemon = true) {
            runCatching {
                while (true) {
                    val packet = DatagramPacket(ByteArray(1024), 1024)
                    socket.receive(packet)
                    val data = packet.data.copyOf(packet.length)
                    received += data
                    answer(data)?.let { socket.send(DatagramPacket(it, it.size, packet.socketAddress)) }
                }
            }
        }
        return socket.localPort
    }

    private fun content(
        port: Int,
        payload: String? = null,
        format: UdpDataFormat = UdpDataFormat.TEXT,
        requireResponse: Boolean = true,
        expected: String? = null,
    ) = ProbeContent.Udp(
        hostname = "127.0.0.1",
        port = port,
        format = format,
        payload = payload,
        requireResponse = requireResponse,
        expectedResponse = expected,
    )

    private fun probe(content: ProbeContent.Udp) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "UDP test",
            interval = 60,
            timeout = 1,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.UDP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
