package tmenier.fr.common.enums.monitors

enum class ProbeMonitorLogStatus {
    SUCCESS,
    WARNING,
    PAUSE,
    FAILURE,
    DEGRADED,
    ;

    val isAvailable: Boolean get() = this == SUCCESS || this == DEGRADED
}
