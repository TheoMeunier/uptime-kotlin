package tmenier.fr.schedulers.templates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.encryption.EncryptionService
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.common.enums.monitors.SnmpAuthProtocol
import tmenier.fr.common.enums.monitors.SnmpCondition
import tmenier.fr.common.enums.monitors.SnmpPrivProtocol
import tmenier.fr.common.enums.monitors.SnmpVersion
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.SnmpTimeoutException
import tmenier.fr.schedulers.services.SnmpValue
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

class ProbeProtocolSnmpTest {
    private val encryptionService = EncryptionService("a-brand-new-master-key-of-32-bytes!")
    private val uptime = SnmpValue("TimeTicks", "123456", BigDecimal(123456))
    private val description = SnmpValue("STRING", "Linux router 6.1", null)

    @Test
    fun `compares numbers numerically and text as text`() {
        assertTrue(ProbeProtocolSnmp.matches(uptime, SnmpCondition.ANY, null))
        assertTrue(ProbeProtocolSnmp.matches(uptime, SnmpCondition.GREATER_THAN, "0"))
        assertTrue(ProbeProtocolSnmp.matches(uptime, SnmpCondition.EQUALS, "123456.0"))
        assertTrue(ProbeProtocolSnmp.matches(uptime, SnmpCondition.LESS_OR_EQUAL, "123456"))
        assertFalse(ProbeProtocolSnmp.matches(uptime, SnmpCondition.LESS_THAN, "100"))
        assertTrue(ProbeProtocolSnmp.matches(uptime, SnmpCondition.NOT_EQUALS, "1"))
        assertTrue(ProbeProtocolSnmp.matches(description, SnmpCondition.CONTAINS, "router"))
        assertTrue(ProbeProtocolSnmp.matches(description, SnmpCondition.EQUALS, " Linux router 6.1 "))
        assertFalse(ProbeProtocolSnmp.matches(description, SnmpCondition.EQUALS, "linux router 6.1"))
    }

    @Test
    fun `refuses to order a value that is not a number`() {
        val error =
            assertThrows<IllegalArgumentException> {
                ProbeProtocolSnmp.matches(description, SnmpCondition.GREATER_THAN, "3")
            }

        assertTrue(error.message!!.contains("is not a number"), error.message)
    }

    @Test
    fun `succeeds when the condition holds and decrypts the secrets`() {
        var received: ProbeContent.Snmp? = null
        val executor =
            ProbeProtocolSnmp(
                { content, _ ->
                    received = content
                    uptime
                },
                encryptionService,
            )
        val content =
            content(SnmpCondition.GREATER_THAN, "0").copy(
                version = SnmpVersion.V3,
                community = null,
                username = "monitor",
                authProtocol = SnmpAuthProtocol.SHA256,
                authPassword = encryptionService.encrypt("authpass123"),
                privProtocol = SnmpPrivProtocol.AES128,
                privPassword = encryptionService.encrypt("privpass123"),
            )

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertTrue(result.message.startsWith("SNMP 1.3.6.1.2.1.1.3.0 = \"123456\" (TimeTicks) in "), result.message)
        assertEquals("authpass123", received?.authPassword)
        assertEquals("privpass123", received?.privPassword)
    }

    @Test
    fun `fails with the value and the expectation when the condition does not hold`() {
        val executor = ProbeProtocolSnmp({ _, _ -> uptime }, encryptionService)
        val content = content(SnmpCondition.LESS_THAN, "100")

        val result = executor.execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals(
            "SNMP condition not met: 1.3.6.1.2.1.1.3.0 = \"123456\" (TimeTicks), expected < \"100\"",
            result.message,
        )
    }

    @Test
    fun `returns warning on a client error when a retry remains`() {
        val executor = ProbeProtocolSnmp({ _, _ -> throw SnmpTimeoutException("no response from the agent within 5s") }, encryptionService)
        val content = content(SnmpCondition.ANY, null)

        val result = executor.execute(probe(content), content, false)

        assertEquals(ProbeMonitorLogStatus.WARNING, result.status)
        assertEquals("SNMP check failed: no response from the agent within 5s", result.message)
    }

    private fun content(
        condition: SnmpCondition,
        expected: String?,
    ) = ProbeContent.Snmp(
        host = "192.0.2.10",
        community = encryptionService.encrypt("public"),
        oid = "1.3.6.1.2.1.1.3.0",
        condition = condition,
        expectedValue = expected,
    )

    private fun probe(content: ProbeContent.Snmp) =
        ProbeDTO(
            id = UUID.randomUUID(),
            name = "SNMP test",
            interval = 60,
            timeout = 5,
            retry = 1,
            intervalRetry = 1,
            enabled = true,
            protocol = ProbeProtocol.SNMP,
            description = null,
            lastRun = null,
            status = ProbeMonitorLogStatus.SUCCESS,
            content = content,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
