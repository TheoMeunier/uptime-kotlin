package fr.tmenier.core.probes.execution

import fr.tmenier.databases.probes.repositories.ProbeCheckTaskRepository
import fr.tmenier.platform.logging.logger
import io.quarkus.scheduler.Scheduled
import jakarta.annotation.PostConstruct
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class ProbeSchedulerService(
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
    private val schedulerStrategy: SchedulerStrategy,
    config: SchedulerConfig,
) {
    private val region: String = config.worker().name()

    @PostConstruct
    fun started() {
        logger.info { "Probe scheduler started: strategy=${schedulerStrategy.value}, defaultRegion=$region, pollInterval=1s" }
    }

    @Scheduled(every = "1s", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    fun enqueueDueChecks() {
        if (!schedulerStrategy.runsBackgroundJobs) return

        try {
            val count = probeCheckTaskRepository.ensureScheduledProbeChecks(region)
            if (count > 0) {
                logger.info { "Scheduled $count next Probe Check task(s) in PostgreSQL" }
            }
        } catch (error: Exception) {
            logger.error(error) { "Failed to schedule next Probe Check tasks" }
        }
    }
}
