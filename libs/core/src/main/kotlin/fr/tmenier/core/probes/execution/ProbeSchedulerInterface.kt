package fr.tmenier.core.probes.execution

import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult

interface ProbeSchedulerInterface {
    val protocol: ProbeProtocol

    fun check(
        probe: ProbeDTO,
        isLastAttempt: Boolean,
    ): ProbeResult
}

interface ProbeSchedulerInterfaceType<T : ProbeContent> : ProbeSchedulerInterface {
    fun execute(
        probe: ProbeDTO,
        content: T,
        isLastAttempt: Boolean,
    ): ProbeResult
}
