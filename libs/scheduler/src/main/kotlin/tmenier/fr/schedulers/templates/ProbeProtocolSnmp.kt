package tmenier.fr.schedulers.templates

import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.common.enums.monitors.SnmpCondition
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.SnmpClient
import tmenier.fr.schedulers.services.SnmpValue

@ApplicationScoped
class ProbeProtocolSnmp(
    private val client: SnmpClient,
    private val encryptionService: EncryptionService,
) : ProbeProtocolAbstract<ProbeContent.Snmp>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Snmp,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            val value = client.get(reveal(content), timeoutOf(probe))
            val responseTime = getResponseTime(start)
            val description = "${content.oid} = ${display(value)}"

            if (matches(value, content.condition, content.expectedValue)) {
                ProbeResult(
                    status = ProbeMonitorLogStatus.SUCCESS,
                    responseTime = responseTime,
                    message = "SNMP $description in ${responseTime}ms",
                    runAt = start,
                )
            } else {
                ProbeResult(
                    status = failureStatus(isLastAttempt, probe),
                    responseTime = responseTime,
                    message = "SNMP condition not met: $description, expected ${expectation(content)}",
                    runAt = start,
                )
            }
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "SNMP check failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.SNMP

    private fun reveal(content: ProbeContent.Snmp): ProbeContent.Snmp =
        content.copy(
            community = content.community?.let(encryptionService::decryptIfEncrypted),
            authPassword = content.authPassword?.let(encryptionService::decryptIfEncrypted),
            privPassword = content.privPassword?.let(encryptionService::decryptIfEncrypted),
        )

    private fun display(value: SnmpValue): String {
        val text = if (value.text.length > MAX_VALUE_LENGTH) value.text.take(MAX_VALUE_LENGTH) + "…" else value.text
        return "\"$text\" (${value.type})"
    }

    private fun expectation(content: ProbeContent.Snmp): String {
        val expected = "\"${content.expectedValue.orEmpty()}\""
        return when (content.condition) {
            SnmpCondition.ANY -> "any value"
            SnmpCondition.EQUALS -> "= $expected"
            SnmpCondition.NOT_EQUALS -> "≠ $expected"
            SnmpCondition.GREATER_THAN -> "> $expected"
            SnmpCondition.GREATER_OR_EQUAL -> "≥ $expected"
            SnmpCondition.LESS_THAN -> "< $expected"
            SnmpCondition.LESS_OR_EQUAL -> "≤ $expected"
            SnmpCondition.CONTAINS -> "to contain $expected"
        }
    }

    private fun failureStatus(
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus =
        if (isLastAttempt || probe.status == ProbeMonitorLogStatus.FAILURE) {
            ProbeMonitorLogStatus.FAILURE
        } else {
            ProbeMonitorLogStatus.WARNING
        }

    companion object {
        private const val MAX_VALUE_LENGTH = 200

        fun matches(
            value: SnmpValue,
            condition: SnmpCondition,
            expectedValue: String?,
        ): Boolean {
            val expected = expectedValue.orEmpty().trim()
            val expectedNumber = expected.toBigDecimalOrNull()
            val actual = value.text.trim()
            val numeric = value.number

            return when (condition) {
                SnmpCondition.ANY -> true
                SnmpCondition.CONTAINS -> actual.contains(expected)
                SnmpCondition.EQUALS ->
                    if (numeric != null && expectedNumber != null) numeric.compareTo(expectedNumber) == 0 else actual == expected
                SnmpCondition.NOT_EQUALS ->
                    if (numeric != null && expectedNumber != null) numeric.compareTo(expectedNumber) != 0 else actual != expected
                else -> {
                    requireNotNull(expectedNumber) { "expected value \"$expected\" is not a number" }
                    val number =
                        requireNotNull(value.number) { "value \"$actual\" (${value.type}) is not a number" }
                    val comparison = number.compareTo(expectedNumber)
                    when (condition) {
                        SnmpCondition.GREATER_THAN -> comparison > 0
                        SnmpCondition.GREATER_OR_EQUAL -> comparison >= 0
                        SnmpCondition.LESS_THAN -> comparison < 0
                        else -> comparison <= 0
                    }
                }
            }
        }
    }
}
