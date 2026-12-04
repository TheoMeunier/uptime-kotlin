package tmenier.fr.schedulers.queue

import fr.tmenier.platform.logging.logger
import io.quarkus.scheduler.Scheduled
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.RollbackException
import org.eclipse.microprofile.config.inject.ConfigProperty
import tmenier.fr.common.config.SchedulerStrategy
import tmenier.fr.databases.repositories.WorkerHeartbeatRepository
import java.net.InetAddress

@ApplicationScoped
class WorkerRegistry(
    private val workerHeartbeatRepository: WorkerHeartbeatRepository,
    private val schedulerStrategy: SchedulerStrategy,
) {
    @ConfigProperty(name = "scheduler.worker.name", defaultValue = "default")
    private lateinit var myRegion: String

    private val workerId by lazy { "$myRegion-${InetAddress.getLocalHost().hostName}" }

    @Scheduled(every = "10s", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    fun heartbeat() {
        if (!schedulerStrategy.runsBackgroundJobs) return

        try {
            workerHeartbeatRepository.beat(workerId, myRegion)
        } catch (e: Exception) {
            logger.error(e) { "Failed to send heartbeat for worker $workerId (region $myRegion)" }
        }
    }

    @Scheduled(every = "10m", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    fun purgeStaleHeartbeats() {
        if (!schedulerStrategy.runsBackgroundJobs) return

        try {
            val purged = workerHeartbeatRepository.purgeStale()
            if (purged > 0) logger.info { "Purged $purged stale worker heartbeat(s)" }
        } catch (e: Exception) {
            if (e.isTransactionRolledBack()) {
                logger.warn { "Stale worker heartbeats purge rolled back (${e.message}), retrying in 10 minutes" }
            } else {
                logger.warn(e) { "Failed to purge stale worker heartbeats" }
            }
        }
    }

    private fun Throwable.isTransactionRolledBack(): Boolean = generateSequence(this) { it.cause }.any { it is RollbackException }

    fun activeWorkerCount(): Int = workerHeartbeatRepository.activeWorkerCount()

    fun activeWorkerCountInRegion(): Int = workerHeartbeatRepository.activeWorkerCount(myRegion)
}
