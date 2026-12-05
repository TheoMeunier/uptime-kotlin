package fr.tmenier.core.notifications.service

import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.databases.dtos.ProbeDTO
import java.time.Duration

interface NotificationInterfaces {
    fun getNotificationType(): String
}

interface TypedNotificationInterfaces<T> : NotificationInterfaces {
    fun sendSuccess(
        content: T,
        probe: ProbeDTO,
        result: ProbeResult,
        downtime: Duration?,
    )

    fun sendFailure(
        content: T,
        probe: ProbeDTO,
        result: ProbeResult,
    )

    fun sendDegraded(
        content: T,
        probe: ProbeDTO,
        result: ProbeResult,
    ) = sendFailure(content, probe, result)

    fun sendReminder(
        content: T,
        probe: ProbeDTO,
        result: ProbeResult,
        reminderIndex: Int,
    ) = sendFailure(content, probe, result)

    fun sendTest(content: T)
}
