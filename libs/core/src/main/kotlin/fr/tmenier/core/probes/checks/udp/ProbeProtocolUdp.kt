package fr.tmenier.core.probes.checks.udp

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.model.UdpDataFormat
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.PortUnreachableException
import java.net.SocketTimeoutException
import java.time.Duration
import java.time.Instant

@ApplicationScoped
class ProbeProtocolUdp : ProbeProtocolAbstract<ProbeContent.Udp>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Udp,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            exchange(content, timeoutOf(probe), start)
        } catch (_: PortUnreachableException) {
            failure(start, "UDP check failed: port unreachable, nothing is listening on port ${content.port}", isLastAttempt, probe)
        } catch (_: SocketTimeoutException) {
            failure(start, "UDP check failed: no response within ${timeoutSeconds(probe)}s", isLastAttempt, probe)
        } catch (error: UnexpectedUdpResponseException) {
            failure(start, error.describe(), isLastAttempt, probe)
        } catch (error: Exception) {
            failure(start, "UDP check failed: ${error.describe()}", isLastAttempt, probe)
        }
    }

    override val protocol = ProbeProtocol.UDP

    private fun exchange(
        content: ProbeContent.Udp,
        timeout: Duration,
        start: Instant,
    ): ProbeResult {
        val address = InetSocketAddress(content.hostname, content.port)
        require(!address.isUnresolved) { "unknown host ${content.hostname}" }
        val payload = UdpPayload.decode(content.payload.orEmpty(), content.format).takeIf { it.isNotEmpty() } ?: EMPTY_PAYLOAD

        DatagramSocket().use { socket ->
            socket.connect(address)
            socket.send(DatagramPacket(payload, payload.size))
            val sentIn = getResponseTime(start)

            val wait = if (content.requireResponse) timeout.toMillis() - sentIn else minOf(timeout.toMillis(), SILENCE_WAIT_MS)
            socket.soTimeout = wait.toInt().coerceAtLeast(1)
            val packet = DatagramPacket(ByteArray(MAX_DATAGRAM), MAX_DATAGRAM)
            try {
                socket.receive(packet)
            } catch (timeoutError: SocketTimeoutException) {
                if (content.requireResponse) throw timeoutError

                return success(start, sentIn, "UDP datagram sent, no response and port not reported closed")
            }

            val responseTime = getResponseTime(start)
            val response = packet.data.copyOf(packet.length)
            verify(response, content)
            return success(start, responseTime, "UDP response of ${response.size} bytes in ${responseTime}ms")
        }
    }

    private fun verify(
        response: ByteArray,
        content: ProbeContent.Udp,
    ) {
        val expected = content.expectedResponse?.takeIf { content.requireResponse } ?: return
        if (UdpPayload.contains(response, UdpPayload.decode(expected, content.format))) return
        throw UnexpectedUdpResponseException("UDP response does not contain \"$expected\": received \"${preview(response, content.format)}\"")
    }

    private fun preview(
        response: ByteArray,
        format: UdpDataFormat,
    ): String {
        val text = response.toString(Charsets.UTF_8)
        val printable = format == UdpDataFormat.TEXT && text.none { it == '\uFFFD' || (it.isISOControl() && it !in "\t\r\n") }
        val shown = if (printable) text else response.take(MAX_PREVIEW).joinToString(" ") { "%02x".format(it) }
        return if (shown.length > MAX_PREVIEW) shown.take(MAX_PREVIEW) + "…" else shown
    }

    private fun success(
        start: Instant,
        responseTime: Long,
        message: String,
    ) = ProbeResult(
        status = ProbeMonitorLogStatus.SUCCESS,
        responseTime = responseTime,
        message = message,
        runAt = start,
    )

    private fun failure(
        start: Instant,
        message: String,
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ) = ProbeResult(
        status =
            if (isLastAttempt || probe.status == ProbeMonitorLogStatus.FAILURE) {
                ProbeMonitorLogStatus.FAILURE
            } else {
                ProbeMonitorLogStatus.WARNING
            },
        responseTime = getResponseTime(start),
        message = message,
        runAt = start,
    )

    private class UnexpectedUdpResponseException(
        message: String,
    ) : RuntimeException(message)

    private companion object {
        const val MAX_DATAGRAM = 65_535
        const val MAX_PREVIEW = 200
        const val SILENCE_WAIT_MS = 1_000L

        val EMPTY_PAYLOAD = byteArrayOf(0)
    }
}
