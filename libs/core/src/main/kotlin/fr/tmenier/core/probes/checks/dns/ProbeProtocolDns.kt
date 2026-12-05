package fr.tmenier.core.probes.checks.dns

import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.DnsRecordType
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import org.minidns.dnsmessage.DnsMessage
import org.minidns.dnsmessage.Question
import org.minidns.dnsqueryresult.StandardDnsQueryResult
import org.minidns.record.A
import org.minidns.record.AAAA
import org.minidns.record.CNAME
import org.minidns.record.Data
import org.minidns.record.MX
import org.minidns.record.Record
import org.minidns.record.TXT
import org.minidns.source.NetworkDataSource
import java.net.InetAddress
import java.net.URI

@ApplicationScoped
class ProbeProtocolDns : ProbeProtocolAbstract<ProbeContent.Dns>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Dns,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            val dnsServerAddress = InetAddress.getByName(content.dnsServer)

            val customDataSource =
                object : NetworkDataSource() {
                    override fun query(
                        message: DnsMessage,
                        address: InetAddress,
                        port: Int,
                    ): StandardDnsQueryResult? = super.query(message, dnsServerAddress, content.dnsPort)
                }.apply {
                    setTimeout(timeoutOf(probe).toMillis().toInt())
                }

            val recordType =
                when (content.recordType ?: DnsRecordType.A) {
                    DnsRecordType.A -> Record.TYPE.A
                    DnsRecordType.AAAA -> Record.TYPE.AAAA
                    DnsRecordType.CNAME -> Record.TYPE.CNAME
                    DnsRecordType.MX -> Record.TYPE.MX
                    DnsRecordType.TXT -> Record.TYPE.TXT
                }

            val hostname =
                try {
                    URI(content.hostname).host ?: content.hostname
                } catch (e: Exception) {
                    content.hostname
                        .removePrefix("https://")
                        .removePrefix("http://")
                        .trimEnd('/')
                }

            val question = Question(hostname, recordType)
            val rawMessage =
                DnsMessage
                    .builder()
                    .setQuestion(question)
                    .setRecursionDesired(true)
                    .build()

            val result =
                customDataSource.query(rawMessage, dnsServerAddress, content.dnsPort)
                    ?: throw Exception("No response from DNS server")

            val answerRecords =
                result.response.answerSection
                    .filter { it.type == recordType }

            if (answerRecords.isEmpty()) {
                throw Exception("No ${content.recordType} record found for ${content.hostname}")
            }

            val description = buildRecordDescription(content.recordType ?: DnsRecordType.A, answerRecords)

            ProbeResult(
                status = ProbeMonitorLogStatus.SUCCESS,
                responseTime = getResponseTime(start),
                message = "DNS lookup successful: $description in ${getResponseTime(start)} ms",
                runAt = start,
            )
        } catch (e: Exception) {
            ProbeResult(
                status = getStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "DNS lookup failed: ${e.describe()}",
                runAt = start,
            )
        }
    }

    private fun buildRecordDescription(
        recordType: DnsRecordType,
        records: List<Record<out Data>>,
    ): String =
        when (recordType) {
            DnsRecordType.A -> {
                val aRecords = records.filter { it.type == Record.TYPE.A }
                if (aRecords.isEmpty()) throw Exception("No A record found")
                "${aRecords.size} A record(s): ${aRecords.joinToString { (it.payloadData as A).toString() }}"
            }

            DnsRecordType.AAAA -> {
                val aaaaRecords = records.filter { it.type == Record.TYPE.AAAA }
                if (aaaaRecords.isEmpty()) throw Exception("No AAAA record found")
                "${aaaaRecords.size} AAAA record(s): ${aaaaRecords.joinToString { (it.payloadData as AAAA).toString() }}"
            }

            DnsRecordType.CNAME -> {
                val cnameRecords = records.filter { it.type == Record.TYPE.CNAME }
                if (cnameRecords.isEmpty()) throw Exception("No CNAME record found — l'apex domain (ex: example.com) ne peut pas avoir de CNAME")
                "${cnameRecords.size} CNAME record(s): ${cnameRecords.joinToString { (it.payloadData as CNAME).target.toString() }}"
            }

            DnsRecordType.MX -> {
                val mxRecords = records.filter { it.type == Record.TYPE.MX }
                if (mxRecords.isEmpty()) throw Exception("No MX record found")
                val sorted = mxRecords.sortedBy { (it.payloadData as MX).priority }
                "${sorted.size} MX record(s): ${
                    sorted.joinToString {
                        val mx = it.payloadData as MX
                        "${mx.target} (priority: ${mx.priority})"
                    }
                }"
            }

            DnsRecordType.TXT -> {
                val txtRecords = records.filter { it.type == Record.TYPE.TXT }
                if (txtRecords.isEmpty()) throw Exception("No TXT record found")
                "${txtRecords.size} TXT record(s): ${
                    txtRecords.joinToString {
                        "\"${(it.payloadData as TXT).text}\""
                    }
                }"
            }
        }

    override val protocol = ProbeProtocol.DNS

    private fun getStatus(
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus =
        when {
            isLastAttempt -> ProbeMonitorLogStatus.FAILURE
            probe.status == ProbeMonitorLogStatus.FAILURE -> ProbeMonitorLogStatus.FAILURE
            else -> ProbeMonitorLogStatus.WARNING
        }
}
