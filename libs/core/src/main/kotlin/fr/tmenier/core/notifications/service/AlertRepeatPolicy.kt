package fr.tmenier.core.notifications.service

import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import java.time.Instant

object AlertRepeatPolicy {
    fun isDue(
        status: ProbeMonitorLogStatus,
        alertedStatus: ProbeMonitorLogStatus,
        alertRepeatSeconds: Int,
        nextAlertAt: Instant?,
        at: Instant,
        acknowledged: Boolean,
    ): Boolean {
        if (alertRepeatSeconds <= 0) return false
        if (acknowledged) return false
        if (status != ProbeMonitorLogStatus.FAILURE) return false
        if (alertedStatus != ProbeMonitorLogStatus.FAILURE) return false

        return nextAlertAt != null && !nextAlertAt.isAfter(at)
    }

    fun deadlineAfter(
        at: Instant,
        alertRepeatSeconds: Int,
    ): Instant? = if (alertRepeatSeconds > 0) at.plusSeconds(alertRepeatSeconds.toLong()) else null
}
