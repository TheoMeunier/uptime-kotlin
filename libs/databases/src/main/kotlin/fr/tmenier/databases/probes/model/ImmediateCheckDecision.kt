package fr.tmenier.databases.probes.model

enum class ImmediateCheckDecision {
    PULL_JOB_FORWARD,
    PULL_PROBE_SCHEDULE_FORWARD,
    DO_NOTHING_ALREADY_RUNNING,
    DO_NOTHING_DISABLED,
    ;

    fun toOutcome(): ImmediateCheckOutcome =
        when (this) {
            PULL_JOB_FORWARD, PULL_PROBE_SCHEDULE_FORWARD -> ImmediateCheckOutcome.TRIGGERED
            DO_NOTHING_ALREADY_RUNNING -> ImmediateCheckOutcome.ALREADY_RUNNING
            DO_NOTHING_DISABLED -> ImmediateCheckOutcome.DISABLED
        }
}
