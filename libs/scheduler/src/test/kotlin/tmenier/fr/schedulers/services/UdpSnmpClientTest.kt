package tmenier.fr.schedulers.services

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.SnmpAuthProtocol
import tmenier.fr.common.enums.monitors.SnmpVersion
import java.math.BigDecimal
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.time.Duration
import kotlin.concurrent.thread

class UdpSnmpClientTest {
    private val client = UdpSnmpClient()
    private val agents = mutableListOf<DatagramSocket>()

    @AfterEach
    fun closeAgents() = agents.forEach { it.close() }

    @Test
    fun `localizes SNMPv3 keys like RFC 3414 appendix A_3`() {
        val engineId = ByteArray(12).also { it[11] = 2 }

        assertEquals("526f5eed9fcce26f8964c2930787d82b", hex(Usm.localizedKey(SnmpAuthProtocol.MD5, "maplesyrup", engineId)))
        assertEquals(
            "6695febc9288e36282235fc7151f128497b38f3f",
            hex(Usm.localizedKey(SnmpAuthProtocol.SHA1, "maplesyrup", engineId)),
        )
    }

    @Test
    fun `encodes and decodes OIDs, including large arcs`() {
        listOf("1.3.6.1.2.1.1.3.0", "1.3.6.1.4.1.4294967295.0", "2.999.3").forEach { oid ->
            val encoded = Ber.oid(oid)
            assertEquals(oid, Ber.decodeOid(encoded.copyOfRange(2, encoded.size)))
        }
        assertEquals(listOf(1L, 3L, 6L), Ber.parseOid(" .1.3.6 "))
        listOf("1", "3.1", "1.40", "1.3.x", "1..3", "1.3.4294967296").forEach { oid ->
            assertThrows<IllegalArgumentException>(oid) { Ber.parseOid(oid) }
        }
    }

    @Test
    fun `reads a value with SNMPv2c`() {
        val requests = mutableListOf<Pair<Long, String>>()
        val port =
            agent { version, community, requestId, _ ->
                requests += version to community
                response(version, community, requestId, value = Ber.tlv(Ber.TIMETICKS, byteArrayOf(0x01, 0xE2.toByte(), 0x40)))
            }

        val value = client.get(content(port), Duration.ofSeconds(2))

        assertEquals(SnmpValue("TimeTicks", "123456", BigDecimal(123456)), value)
        assertEquals(listOf(1L to "public"), requests)
    }

    @Test
    fun `sends version 0 for SNMPv1 and reports errors`() {
        val port = agent { version, community, requestId, _ -> response(version, community, requestId, errorStatus = 2) }

        val error = assertThrows<SnmpException> { client.get(content(port, SnmpVersion.V1), Duration.ofSeconds(2)) }

        assertTrue(error.message!!.contains("noSuchName"), error.message)
    }

    @Test
    fun `explains a missing instance`() {
        val port =
            agent { version, community, requestId, _ ->
                response(version, community, requestId, value = Ber.tlv(Ber.NO_SUCH_INSTANCE, ByteArray(0)))
            }

        val error = assertThrows<SnmpException> { client.get(content(port), Duration.ofSeconds(2)) }

        assertTrue(error.message!!.contains("no such instance"), error.message)
    }

    @Test
    fun `ignores answers to other requests and decodes strings`() {
        val port =
            agent { version, community, requestId, _ ->
                response(version, community, requestId + 1, value = Ber.octets("stale".toByteArray())) +
                    response(version, community, requestId, value = Ber.octets("  42 ".toByteArray()))
            }

        val value = client.get(content(port), Duration.ofSeconds(2))

        assertEquals("STRING", value.type)
        assertEquals(BigDecimal(42), value.number)
    }

    @Test
    fun `times out when the agent stays silent`() {
        val port = agent { _, _, _, _ -> null }

        val error = assertThrows<SnmpTimeoutException> { client.get(content(port), Duration.ofSeconds(1)) }

        assertTrue(error.message!!.contains("within 1s"), error.message)
    }

    private fun agent(answer: (Long, String, Long, String) -> Any?): Int {
        val socket = DatagramSocket(0, InetAddress.getLoopbackAddress())
        agents += socket
        thread(isDaemon = true) {
            val buffer = ByteArray(65_535)
            runCatching {
                while (true) {
                    val packet = DatagramPacket(buffer, buffer.size)
                    socket.receive(packet)
                    val message = BerReader(buffer.copyOf(packet.length)).next(Ber.SEQUENCE).reader()
                    val version = message.next().integer()
                    val community = String(message.next().octets())
                    val pdu = message.next().reader()
                    val requestId = pdu.next().integer()
                    pdu.next()
                    pdu.next()
                    val oid =
                        Ber.decodeOid(
                            pdu
                                .next(Ber.SEQUENCE)
                                .reader()
                                .next(Ber.SEQUENCE)
                                .reader()
                                .next()
                                .bytes(),
                        )
                    val replies =
                        when (val reply = answer(version, community, requestId, oid)) {
                            is List<*> -> reply.filterIsInstance<ByteArray>()
                            is ByteArray -> listOf(reply)
                            else -> emptyList()
                        }
                    replies.forEach { socket.send(DatagramPacket(it, it.size, packet.socketAddress)) }
                }
            }
        }
        return socket.localPort
    }

    private fun response(
        version: Long,
        community: String,
        requestId: Long,
        value: ByteArray = Ber.nullValue(),
        errorStatus: Long = 0,
    ): List<ByteArray> =
        listOf(
            Ber.sequence(
                Ber.integer(version),
                Ber.octets(community.toByteArray()),
                Ber.tlv(
                    Ber.RESPONSE,
                    Ber.concat(
                        Ber.integer(requestId),
                        Ber.integer(errorStatus),
                        Ber.integer(if (errorStatus == 0L) 0 else 1),
                        Ber.sequence(Ber.sequence(Ber.oid(OID), value)),
                    ),
                ),
            ),
        )

    private fun content(
        port: Int,
        version: SnmpVersion = SnmpVersion.V2C,
    ) = ProbeContent.Snmp(host = "127.0.0.1", port = port, version = version, community = "public", oid = OID)

    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

    private companion object {
        const val OID = "1.3.6.1.2.1.1.3.0"
    }
}
