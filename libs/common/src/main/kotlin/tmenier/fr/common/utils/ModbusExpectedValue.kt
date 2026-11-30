package tmenier.fr.common.utils

import tmenier.fr.common.enums.monitors.ModbusRegisterType

object ModbusExpectedValue {
    const val MAX_REGISTER_VALUE = 0xFFFF

    fun parse(
        raw: String?,
        registerType: ModbusRegisterType,
        count: Int,
    ): List<Int>? {
        val trimmed = raw?.trim()
        if (trimmed.isNullOrEmpty()) return null

        val values = trimmed.split(',').map { parseToken(it.trim(), registerType) }
        require(values.size == count) {
            "Expected value must contain $count value(s), one per ${unitName(registerType)} read"
        }
        return values
    }

    fun format(values: List<Int>): String = values.joinToString(",")

    private fun parseToken(
        token: String,
        registerType: ModbusRegisterType,
    ): Int {
        if (registerType.isBit) {
            return when (token.lowercase()) {
                "1", "true" -> 1
                "0", "false" -> 0
                else -> throw IllegalArgumentException("Coil and discrete input values must be 0, 1, true or false")
            }
        }
        val value = token.toIntOrNull()
        require(value != null && value in 0..MAX_REGISTER_VALUE) {
            "Register values must be integers between 0 and $MAX_REGISTER_VALUE"
        }
        return value
    }

    private fun unitName(registerType: ModbusRegisterType): String = if (registerType.isBit) "bit" else "register"
}
