package fr.tmenier.databases.probes.model

enum class ProbeMonitorLogStatus {
    SUCCESS,
    WARNING,
    PAUSE,
    FAILURE,
    DEGRADED,
    ;

    val isAvailable: Boolean get() = this == SUCCESS || this == DEGRADED
}
