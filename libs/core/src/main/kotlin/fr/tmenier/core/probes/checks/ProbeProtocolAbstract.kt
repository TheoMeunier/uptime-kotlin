package fr.tmenier.core.probes.checks

import fr.tmenier.core.probes.execution.ProbeSchedulerInterfaceType
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeResult
import java.time.Duration
import java.time.Instant

abstract class ProbeProtocolAbstract<T : ProbeContent> : ProbeSchedulerInterfaceType<T> {
    override fun check(
        probe: ProbeDTO,
        isLastAttempt: Boolean,
    ): ProbeResult {
        @Suppress("UNCHECKED_CAST")
        val content = protocol.contentClass.cast(probe.content) as T

        return execute(probe, content, isLastAttempt)
    }

    protected fun now(): Instant = Instant.now()

    protected fun getResponseTime(startDateTime: Instant) = Duration.between(startDateTime, Instant.now()).toMillis()

    protected fun timeoutSeconds(probe: ProbeDTO): Int = ProbeTimeout.seconds(probe.timeout)

    protected fun timeoutOf(probe: ProbeDTO): Duration = ProbeTimeout.duration(probe.timeout)
}
