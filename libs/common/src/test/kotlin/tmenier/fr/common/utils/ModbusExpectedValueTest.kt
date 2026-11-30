package tmenier.fr.common.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import tmenier.fr.common.enums.monitors.ModbusRegisterType

class ModbusExpectedValueTest {
    @Test
    fun `no assertion when the value is blank`() {
        assertNull(ModbusExpectedValue.parse(null, ModbusRegisterType.HOLDING_REGISTER, 1))
        assertNull(ModbusExpectedValue.parse("  ", ModbusRegisterType.HOLDING_REGISTER, 1))
    }

    @Test
    fun `parses one register value per register read`() {
        assertEquals(
            listOf(1, 65535, 0),
            ModbusExpectedValue.parse(" 1, 65535 ,0 ", ModbusRegisterType.INPUT_REGISTER, 3),
        )
    }

    @Test
    fun `accepts booleans for coils and discrete inputs`() {
        assertEquals(listOf(1, 0, 1), ModbusExpectedValue.parse("true,0,TRUE", ModbusRegisterType.COIL, 3))
    }

    @Test
    fun `rejects values out of range`() {
        assertThrows<IllegalArgumentException> {
            ModbusExpectedValue.parse("65536", ModbusRegisterType.HOLDING_REGISTER, 1)
        }
        assertThrows<IllegalArgumentException> {
            ModbusExpectedValue.parse("-1", ModbusRegisterType.HOLDING_REGISTER, 1)
        }
        assertThrows<IllegalArgumentException> {
            ModbusExpectedValue.parse("2", ModbusRegisterType.DISCRETE_INPUT, 1)
        }
    }

    @Test
    fun `rejects a value count that differs from the read count`() {
        assertThrows<IllegalArgumentException> {
            ModbusExpectedValue.parse("1,2", ModbusRegisterType.HOLDING_REGISTER, 1)
        }
    }
}
