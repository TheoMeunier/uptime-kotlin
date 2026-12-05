package fr.tmenier.core.probes.execution

import fr.tmenier.core.probes.service.ProbeAttemptPolicy
import fr.tmenier.core.probes.service.ProbeResultService
import fr.tmenier.databases.probes.dtos.StoreProbeCheckTaskDto
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.probes.model.QueueJobStatus
import fr.tmenier.databases.probes.repositories.ProbeCheckTaskRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.probes.repositories.WorkerHeartbeatRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class ProbeAttemptRecorder(
    private val probeCheckTaskRepository: ProbeCheckTaskRepository,
    private val probeRepository: ProbeRepository,
    private val workerHeartbeatRepository: WorkerHeartbeatRepository,
    private val probeResultService: ProbeResultService,
) {
    @Transactional
    fun completeAttempt(
        taskId: UUID,
        workerId: String,
        result: ProbeResult,
        completedAt: Instant,
    ) {
        val task =
            probeCheckTaskRepository.findByIdForUpdate(taskId)
                ?: run {
                    logger.warn { "Cannot record Probe Check task $taskId: queue row no longer exists" }
                    return
                }
        if (task.status != QueueJobStatus.LEASED || task.claimedBy != workerId) {
            logger.warn {
                "Cannot record Probe Check task $taskId: status=${task.status}, " +
                    "leaseOwner=${task.claimedBy}, expectedOwner=$workerId"
            }
            return
        }

        val probe = probeRepository.findByIdForUpdate(task.probeId)
        if (probe == null || !probe.enabled) {
            logger.info { "Deleting Probe Check task $taskId without result: probe ${task.probeId} is deleted or disabled" }
            probeCheckTaskRepository.deleteTask(task)
            return
        }

        val previousStatus = probe.status
        val durableStatus =
            ProbeAttemptPolicy.durableStatus(
                resultStatus = result.status,
                currentStatus = probe.status,
                attemptNumber = task.attemptNumber,
                retryCount = probe.retry,
            )
        val durableResult =
            result.copy(
                status = durableStatus,
                runAt = completedAt,
            )

        val stored =
            probeResultService.saveProbeMonitorLog(
                probeId = probe.id,
                runAt = completedAt,
                result = durableResult,
                checkTaskId = task.id,
            )

        probeCheckTaskRepository.deleteTask(task)

        if (!stored) {
            logger.warn {
                "Probe Check task $taskId was already persisted; deleted duplicate queue row"
            }
            return
        }

        logger.debug {
            "Persisted Probe Check task $taskId: probe=${probe.id}, attempt=${task.attemptNumber}, " +
                "status=$durableStatus; deleted completed queue row"
        }

        if (previousStatus != durableStatus) {
            logger.info {
                "Probe ${probe.id} status changed $previousStatus -> $durableStatus " +
                    "(task=$taskId, attempt=${task.attemptNumber}, region=${task.region})"
            }
        }

        if (durableStatus == ProbeMonitorLogStatus.WARNING) {
            val nextRegion = selectNextRegion(task.region, probe.regionsOrder)
            val retry =
                probeCheckTaskRepository.store(
                    StoreProbeCheckTaskDto(
                        probeId = probe.id,
                        region = nextRegion,
                        attemptNumber = task.attemptNumber + 1,
                        scheduleAt = completedAt.plusSeconds(probe.intervalRetry.toLong()),
                        availableAt = completedAt.plusSeconds(probe.intervalRetry.toLong()),
                        previousFailedAt = completedAt,
                    ),
                )
            logger.info {
                "Scheduled retry task ${retry.id}: probe=${probe.id}, " +
                    "attempt=${retry.attemptNumber}, region=$nextRegion, availableAt=${retry.availableAt}"
            }
        }
    }

    @Transactional
    fun discardDisabledTask(
        taskId: UUID,
        workerId: String,
    ) {
        val task = probeCheckTaskRepository.findByIdForUpdate(taskId) ?: return
        if (task.status == QueueJobStatus.LEASED && task.claimedBy == workerId) {
            probeCheckTaskRepository.deleteTask(task)
            logger.info { "Deleted Probe Check task $taskId for disabled probe ${task.probeId}" }
        }
    }

    private fun selectNextRegion(
        currentRegion: String,
        configuredRegions: com.fasterxml.jackson.databind.JsonNode?,
    ): String {
        val activeRegions = workerHeartbeatRepository.activeRegions()
        val configured =
            if (configuredRegions?.isArray == true) {
                configuredRegions.map { it.asText() }
            } else {
                emptyList()
            }
        val candidates =
            configured
                .filter { it in activeRegions }
                .ifEmpty { activeRegions }
                .ifEmpty { listOf(currentRegion) }

        if (candidates.size == 1) return candidates.first()
        val currentIndex = candidates.indexOf(currentRegion)
        return if (currentIndex >= 0) {
            candidates[(currentIndex + 1) % candidates.size]
        } else {
            candidates.first { it != currentRegion }
        }
    }
}
