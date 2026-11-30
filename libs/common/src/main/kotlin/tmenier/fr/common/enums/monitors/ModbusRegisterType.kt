package tmenier.fr.common.enums.monitors

enum class ModbusRegisterType(
    val functionCode: Int,
    val isBit: Boolean,
) {
    COIL(0x01, true),
    DISCRETE_INPUT(0x02, true),
    HOLDING_REGISTER(0x03, false),
    INPUT_REGISTER(0x04, false),
}
