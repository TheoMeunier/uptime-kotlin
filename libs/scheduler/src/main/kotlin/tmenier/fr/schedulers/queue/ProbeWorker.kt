package tmenier.fr.schedulers.queue

import fr.tmenier.platform.concurrent.shutdownGracefully
import fr.tmenier.platform.logging.logger
import io.quarkus.scheduler.Scheduled
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty
import tmenier.fr.common.config.SchedulerStrategy
import tmenier.fr.common.enums.probes.QueueJobStatus
import tmenier.fr.databases.repositories.ProbeCheckTaskRepository
import tmenier.fr.schedulers.metrics.ProbeCheckMetrics
import java.net.InetAddress
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicInteger

@ApplicationScoped
class ProbeWorker(
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
    private val probeWorkerService: ProbeWorkerService,
    private val probeLoopHeartbeat: ProbeLoopHeartbeat,
    private val schedulerStrategy: SchedulerStrategy,
    private val probeCheckMetrics: ProbeCheckMetrics,
) {
    @ConfigProperty(name = "scheduler.worker.name", defaultValue = "default")
    lateinit var region: String

    @ConfigProperty(name = "scheduler.worker.concurrency", defaultValue = "4")
    var concurrency: Int = 4

    private val leaseDuration = Duration.ofMinutes(2)
    private val shutdownTimeout = Duration.ofSeconds(30)

    @Volatile
    private var stopping = false

    private val activeTasks = AtomicInteger()
    private val activeTaskIds = ConcurrentHashMap.newKeySet<java.util.UUID>()
    private val threadSequence = AtomicInteger()
    private lateinit var executor: ExecutorService
    private val workerId by lazy { "$region-${InetAddress.getLocalHost().hostName}" }

    @PostConstruct
    fun started() {
        require(concurrency > 0) { "scheduler.worker.concurrency must be greater than zero" }
        executor =
            Executors.newFixedThreadPool(concurrency) { runnable ->
                Thread(runnable, "probe-worker-${threadSequence.incrementAndGet()}")
            }
        if (schedulerStrategy.runsBackgroundJobs) {
            probeCheckMetrics.bindWorker(region, concurrency, activeTasks)
        }
        logger.info {
            "Probe worker started: workerId=$workerId, region=$region, strategy=${schedulerStrategy.value}, " +
                "concurrency=$concurrency, leaseDuration=${leaseDuration.seconds}s"
        }
    }

    @Scheduled(every = "1s", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    fun executeDueTasks() {
        probeLoopHeartbeat.tick()

        if (!schedulerStrategy.runsBackgroundJobs || stopping) return

        val capacity = concurrency - activeTasks.get()
        if (capacity <= 0) return

        val tasks =
            try {
                probeCheckTaskRepository.claimPendingTasks(
                    region = region,
                    workerId = workerId,
                    limit = capacity,
                    leaseDuration = leaseDuration,
                )
            } catch (error: Exception) {
                logger.error(error) { "Failed to claim Probe Check tasks for region $region" }
                return
            }

        if (tasks.isNotEmpty()) {
            logger.debug {
                "Claimed ${tasks.size} Probe Check task(s): " +
                    tasks.joinToString { task ->
                        "${task.id}(probe=${task.probeId},attempt=${task.attemptNumber})"
                    }
            }
        }

        tasks.forEach { task ->
            activeTasks.incrementAndGet()
            activeTaskIds.add(task.id)
            try {
                executor.submit {
                    try {
                        logger.debug {
                            "Starting Probe Check task ${task.id}: probe=${task.probeId}, " +
                                "attempt=${task.attemptNumber}, region=${task.region}"
                        }
                        probeWorkerService.execute(task, workerId)
                        logger.debug { "Finished Probe Check task ${task.id}" }
                    } catch (error: Exception) {
                        logger.error(error) { "Technical failure executing Probe Check task ${task.id}" }
                        val outcome =
                            probeCheckTaskRepository.markTechnicalFailure(
                                taskId = task.id,
                                workerId = workerId,
                                message = error.message ?: "Unknown Probe Check processing error",
                            )
                        when (outcome) {
                            QueueJobStatus.DEAD ->
                                logger.warn {
                                    "Probe Check task ${task.id} moved to dead-letter: probe=${task.probeId}, " +
                                        "maximum technical delivery attempts reached"
                                }
                            QueueJobStatus.PENDING ->
                                logger.info {
                                    "Probe Check task ${task.id} rescheduled after technical failure: probe=${task.probeId}"
                                }
                            else -> Unit
                        }
                    } finally {
                        activeTaskIds.remove(task.id)
                        activeTasks.decrementAndGet()
                    }
                }
            } catch (_: RejectedExecutionException) {
                activeTaskIds.remove(task.id)
                activeTasks.decrementAndGet()
                logger.warn { "Probe Check task ${task.id} not started: worker is stopping, lease will expire" }
            }
        }
    }

    @Scheduled(every = "30s", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    fun maintainLeases() {
        if (!schedulerStrategy.runsBackgroundJobs) return

        probeCheckTaskRepository.renewLeases(workerId, leaseDuration, activeTaskIds)
        val deadLettered = probeCheckTaskRepository.deadLetterExpiredLeases()
        if (deadLettered > 0) {
            logger.warn { "Moved $deadLettered Probe Check task(s) with expired leases to dead-letter" }
        }
    }

    @PreDestroy
    fun close() {
        stopping = true
        logger.info {
            "Stopping Probe worker $workerId with ${activeTasks.get()} active task(s)"
        }
        executor.shutdownGracefully("Probe worker $workerId", shutdownTimeout)
        releaseUnfinishedTasks()
    }

    private fun releaseUnfinishedTasks() {
        val unfinished = activeTaskIds.toList()
        if (!schedulerStrategy.runsBackgroundJobs || unfinished.isEmpty()) return
        try {
            val released = probeCheckTaskRepository.releaseLeases(workerId, unfinished)
            if (released > 0) {
                logger.info { "Released $released unfinished Probe Check task(s) back to the queue" }
            }
        } catch (error: Exception) {
            logger.warn(error) { "Could not release unfinished Probe Check tasks: their leases will expire" }
        }
    }
}
