package fr.tmenier.core.probes.service

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus

object ProbeAttemptPolicy {
    fun durableStatus(
        resultStatus: ProbeMonitorLogStatus,
        currentStatus: ProbeMonitorLogStatus,
        attemptNumber: Int,
        retryCount: Int,
    ): ProbeMonitorLogStatus {
        val lastAttempt = attemptNumber >= retryCount + 1

        return when (resultStatus) {
            ProbeMonitorLogStatus.WARNING, ProbeMonitorLogStatus.FAILURE -> {
                when {
                    currentStatus == ProbeMonitorLogStatus.FAILURE -> ProbeMonitorLogStatus.FAILURE
                    lastAttempt -> ProbeMonitorLogStatus.FAILURE
                    else -> ProbeMonitorLogStatus.WARNING
                }
            }

            ProbeMonitorLogStatus.DEGRADED -> {
                when {
                    currentStatus == ProbeMonitorLogStatus.FAILURE -> ProbeMonitorLogStatus.DEGRADED
                    currentStatus == ProbeMonitorLogStatus.DEGRADED -> ProbeMonitorLogStatus.DEGRADED
                    lastAttempt -> ProbeMonitorLogStatus.DEGRADED
                    else -> ProbeMonitorLogStatus.WARNING
                }
            }

            ProbeMonitorLogStatus.SUCCESS, ProbeMonitorLogStatus.PAUSE -> {
                ProbeMonitorLogStatus.SUCCESS
            }
        }
    }
}
