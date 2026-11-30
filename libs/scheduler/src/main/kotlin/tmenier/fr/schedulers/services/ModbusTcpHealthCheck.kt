package tmenier.fr.schedulers.services

import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.enums.monitors.ModbusRegisterType
import java.io.DataInputStream
import java.io.EOFException
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicInteger

fun interface ModbusTcpHealthCheck {
    fun read(
        content: ProbeContent.ModbusTcp,
        timeoutSeconds: Int,
    ): List<Int>
}

class ModbusException(
    val functionCode: Int,
    val exceptionCode: Int,
) : IllegalStateException(message(functionCode, exceptionCode)) {
    companion object {
        private fun message(
            functionCode: Int,
            exceptionCode: Int,
        ): String =
            "Modbus exception 0x%02X (%s) for function 0x%02X".format(
                exceptionCode,
                describeExceptionCode(exceptionCode),
                functionCode,
            )

        fun describeExceptionCode(code: Int): String =
            when (code) {
                0x01 -> "illegal function"
                0x02 -> "illegal data address"
                0x03 -> "illegal data value"
                0x04 -> "server device failure"
                0x05 -> "acknowledge"
                0x06 -> "server device busy"
                0x08 -> "memory parity error"
                0x0A -> "gateway path unavailable"
                0x0B -> "gateway target device failed to respond"
                else -> "unknown exception"
            }
    }
}

@ApplicationScoped
class SocketModbusTcpHealthCheck : ModbusTcpHealthCheck {
    private val transactionIds = AtomicInteger(0)

    override fun read(
        content: ProbeContent.ModbusTcp,
        timeoutSeconds: Int,
    ): List<Int> {
        val timeoutMilliseconds = timeoutSeconds * 1_000
        val transactionId = transactionIds.incrementAndGet() and 0xFFFF

        Socket().use { socket ->
            socket.connect(InetSocketAddress(content.host, content.port), timeoutMilliseconds)
            socket.soTimeout = timeoutMilliseconds
            socket.tcpNoDelay = true

            val output = socket.getOutputStream()
            output.write(buildRequest(transactionId, content))
            output.flush()

            return readResponse(DataInputStream(socket.getInputStream()), transactionId, content)
        }
    }

    internal fun buildRequest(
        transactionId: Int,
        content: ProbeContent.ModbusTcp,
    ): ByteArray =
        ByteBuffer
            .allocate(REQUEST_SIZE)
            .putShort(transactionId.toShort())
            .putShort(MODBUS_PROTOCOL_ID.toShort())
            .putShort(REQUEST_PDU_LENGTH.toShort())
            .put(content.unitId.toByte())
            .put(content.registerType.functionCode.toByte())
            .putShort(content.address.toShort())
            .putShort(content.count.toShort())
            .array()

    internal fun readResponse(
        input: DataInputStream,
        expectedTransactionId: Int,
        content: ProbeContent.ModbusTcp,
    ): List<Int> {
        val transactionId = readUnsignedShort(input)
        val protocolId = readUnsignedShort(input)
        val length = readUnsignedShort(input)
        check(protocolId == MODBUS_PROTOCOL_ID) { "Not a Modbus TCP response (protocol id $protocolId)" }
        check(length in 2..MAX_ADU_LENGTH) { "Invalid Modbus TCP response length $length" }
        check(transactionId == expectedTransactionId) {
            "Unexpected Modbus transaction id $transactionId (expected $expectedTransactionId)"
        }

        val frame = ByteArray(length)
        readFully(input, frame)
        val pdu = frame.copyOfRange(1, frame.size)

        val functionCode = pdu[0].toInt() and 0xFF
        val requested = content.registerType.functionCode
        if (functionCode == (requested or EXCEPTION_FLAG)) {
            check(pdu.size >= 2) { "Truncated Modbus exception response" }
            throw ModbusException(requested, pdu[1].toInt() and 0xFF)
        }
        check(functionCode == requested) {
            "Unexpected Modbus function code 0x%02X (expected 0x%02X)".format(functionCode, requested)
        }
        check(pdu.size >= 2) { "Truncated Modbus response" }

        val byteCount = pdu[1].toInt() and 0xFF
        val expectedByteCount = expectedByteCount(content.registerType, content.count)
        check(byteCount == expectedByteCount && pdu.size >= 2 + byteCount) {
            "Unexpected Modbus byte count $byteCount (expected $expectedByteCount)"
        }

        val data = pdu.copyOfRange(2, 2 + byteCount)
        return if (content.registerType.isBit) decodeBits(data, content.count) else decodeRegisters(data)
    }

    private fun expectedByteCount(
        registerType: ModbusRegisterType,
        count: Int,
    ): Int = if (registerType.isBit) (count + 7) / 8 else count * 2

    private fun decodeBits(
        data: ByteArray,
        count: Int,
    ): List<Int> = List(count) { index -> (data[index / 8].toInt() shr (index % 8)) and 1 }

    private fun decodeRegisters(data: ByteArray): List<Int> =
        List(data.size / 2) { index ->
            ((data[index * 2].toInt() and 0xFF) shl 8) or (data[index * 2 + 1].toInt() and 0xFF)
        }

    private fun readUnsignedShort(input: DataInputStream): Int =
        try {
            input.readUnsignedShort()
        } catch (_: EOFException) {
            throw EOFException("Modbus server closed the connection")
        }

    private fun readFully(
        input: DataInputStream,
        buffer: ByteArray,
    ) {
        try {
            input.readFully(buffer)
        } catch (_: EOFException) {
            throw EOFException("Modbus server closed the connection")
        }
    }

    private companion object {
        const val MODBUS_PROTOCOL_ID = 0
        const val REQUEST_PDU_LENGTH = 6
        const val REQUEST_SIZE = 12
        const val MAX_ADU_LENGTH = 254
        const val EXCEPTION_FLAG = 0x80
    }
}
