package tmenier.fr.common.policies

import tmenier.fr.common.enums.probes.ImmediateCheckDecision
import tmenier.fr.common.enums.probes.QueueJobStatus

object ImmediateCheckPolicy {
    fun decide(
        probeEnabled: Boolean,
        activeJobStatus: QueueJobStatus?,
    ): ImmediateCheckDecision =
        when {
            !probeEnabled -> ImmediateCheckDecision.DO_NOTHING_DISABLED
            activeJobStatus == QueueJobStatus.LEASED -> ImmediateCheckDecision.DO_NOTHING_ALREADY_RUNNING
            activeJobStatus == QueueJobStatus.PENDING -> ImmediateCheckDecision.PULL_JOB_FORWARD
            else -> ImmediateCheckDecision.PULL_PROBE_SCHEDULE_FORWARD
        }
}
