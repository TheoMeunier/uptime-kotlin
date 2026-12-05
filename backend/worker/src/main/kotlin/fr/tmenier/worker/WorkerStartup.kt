package fr.tmenier.worker

import fr.tmenier.core.probes.execution.SchedulerStrategy
import fr.tmenier.platform.logging.logger
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes

@ApplicationScoped
class WorkerStartup(
    private val schedulerStrategy: SchedulerStrategy,
) {
    fun onStart(
        @Observes event: StartupEvent,
    ) {
        if (!schedulerStrategy.runsBackgroundJobs) {
            logger.warn {
                "This worker is idle (scheduler.strategy=${schedulerStrategy.value}): " +
                    "set SCHEDULER_STRATEGY=database for it to run the Probe Checks"
            }
        }
    }
}
