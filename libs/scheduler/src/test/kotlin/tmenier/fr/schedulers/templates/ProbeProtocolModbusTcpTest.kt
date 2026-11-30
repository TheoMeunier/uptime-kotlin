package tmenier.fr.schedulers.templates

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.ModbusRegisterType
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.ModbusException
import tmenier.fr.schedulers.services.ModbusTcpHealthCheck
import tmenier.fr.schedulers.services.SocketModbusTcpHealthCheck
import java.io.DataInputStream
import java.io.EOFException
import java.net.ServerSocket
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class ProbeProtocolModbusTcpTest {
    @Test
    fun `builds a read holding registers request`() {
        val request =
            SocketModbusTcpHealthCheck().buildRequest(
                transactionId = 0x1234,
                content = content(unitId = 17, address = 107, count = 3),
            )

        assertArrayEquals(
            bytes(0x12, 0x34, 0x00, 0x00, 0x00, 0x06, 0x11, 0x03, 0x00, 0x6B, 0x00, 0x03),
            request,
        )
    }

    @Test
    fun `reads holding registers from a Modbus server`() {
        val received =
            withServer(respondWith = {
                bytes(0x03, 0x04, 0x02, 0x2B, 0xFF, 0xFF)
            }) { port ->
                assertEquals(
                    listOf(555, 65535),
                    SocketModbusTcpHealthCheck().read(content(port = port, count = 2), timeoutSeconds = 2),
                )
            }

        assertArrayEquals(bytes(0x03, 0x00, 0x00, 0x00, 0x02), received)
    }

    @Test
    fun `decodes coils least significant bit first`() {
        withServer(respondWith = {
            bytes(0x01, 0x02, 0xCD, 0x01)
        }) { port ->
            assertEquals(
                listOf(1, 0, 1, 1, 0, 0, 1, 1, 1, 0),
                SocketModbusTcpHealthCheck().read(
                    content(port = port, registerType = ModbusRegisterType.COIL, count = 10),
                    timeoutSeconds = 2,
                ),
            )
        }
    }

    @Test
    fun `reports Modbus exceptions such as an unreachable gateway target`() {
        withServer(respondWith = { bytes(0x83, 0x0B) }) { port ->
            val error =
                assertThrows<ModbusException> {
                    SocketModbusTcpHealthCheck().read(content(port = port), timeoutSeconds = 2)
                }
            assertEquals(0x0B, error.exceptionCode)
            assertTrue(error.message!!.contains("gateway target device failed to respond"))
        }
    }

    @Test
    fun `fails when the server closes the connection without answering`() {
        withServer(respond = false, respondWith = { ByteArray(0) }) { port ->
            assertThrows<EOFException> {
                SocketModbusTcpHealthCheck().read(content(port = port), timeoutSeconds = 2)
            }
        }
    }

    @Test
    fun `returns success with the value read`() {
        val executor = ProbeProtocolModbusTcp(ModbusTcpHealthCheck { _, _ -> listOf(42) })

        val result = executor.execute(probe(), content(), true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertTrue(result.message.startsWith("Modbus TCP read successful"))
        assertTrue(result.message.contains("value: 42"))
    }

    @Test
    fun `returns success when the expected value matches`() {
        val executor = ProbeProtocolModbusTcp(ModbusTcpHealthCheck { _, _ -> listOf(1, 0) })

        val result = executor.execute(probe(), content(count = 2, expectedValue = "1, 0"), true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
    }

    @Test
    fun `fails when the value read differs from the expected value`() {
        val executor = ProbeProtocolModbusTcp(ModbusTcpHealthCheck { _, _ -> listOf(3) })

        val result = executor.execute(probe(), content(expectedValue = "1"), true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals("Modbus TCP value mismatch: expected 1, read 3", result.message)
    }

    @Test
    fun `returns warning when a retry remains`() {
        val executor = ProbeProtocolModbusTcp(ModbusTcpHealthCheck { _, _ -> error("connection refused") })

        val result = executor.execute(probe(), content(), false)

        assertEquals(ProbeMonitorLogStatus.WARNING, result.status)
        assertTrue(result.message.contains("connection refused"))
    }

    @Test
    fun `passes the probe timeout to the health check`() {
        var received: Int? = null
        val executor =
            ProbeProtocolModbusTcp(
                ModbusTcpHealthCheck { _, timeoutSeconds ->
                    received = timeoutSeconds
                    listOf(0)
                },
            )

        executor.execute(probe(timeout = 12), content(), true)

        assertEquals(12, received)
    }

    private fun withServer(
        respond: Boolean = true,
        respondWith: (ByteArray) -> ByteArray,
        client: (Int) -> Unit,
    ): ByteArray {
        ServerSocket(0).use { server ->
            val executor = Executors.newSingleThreadExecutor()
            try {
                val serverResult =
                    executor.submit<ByteArray> {
                        server.accept().use { socket ->
                            val input = DataInputStream(socket.getInputStream())
                            val header = ByteArray(7)
                            input.readFully(header)
                            val length = ((header[4].toInt() and 0xFF) shl 8) or (header[5].toInt() and 0xFF)
                            val pdu = ByteArray(length - 1)
                            input.readFully(pdu)
                            if (respond) {
                                val answer = respondWith(pdu)
                                val response = ByteArray(7 + answer.size)
                                header.copyInto(response, endIndex = 4)
                                response[4] = ((answer.size + 1) shr 8).toByte()
                                response[5] = (answer.size + 1).toByte()
                                response[6] = header[6]
                                answer.copyInto(response, destinationOffset = 7)
                                socket.getOutputStream().write(response)
                                socket.getOutputStream().flush()
                            }
                            pdu
                        }
                    }

                client(server.localPort)
                return serverResult.get(2, TimeUnit.SECONDS)
            } finally {
                executor.shutdownNow()
            }
        }
    }

    private fun bytes(vararg values: Int): ByteArray = ByteArray(values.size) { values[it].toByte() }

    private fun content(
        port: Int = 502,
        unitId: Int = 1,
        registerType: ModbusRegisterType = ModbusRegisterType.HOLDING_REGISTER,
        address: Int = 0,
        count: Int = 1,
        expectedValue: String? = null,
    ) = ProbeContent.ModbusTcp(
        host = "127.0.0.1",
        port = port,
        unitId = unitId,
        registerType = registerType,
        address = address,
        count = count,
        expectedValue = expectedValue,
    )

    private fun probe(timeout: Int = 5) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "Modbus TCP test",
            interval = 60,
            timeout = timeout,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.MODBUS_TCP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content(),
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
