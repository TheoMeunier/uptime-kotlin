package fr.tmenier.databases.probes.repositories

import fr.tmenier.databases.locks.repositories.AdvisoryLockRepository
import fr.tmenier.databases.probes.dtos.ProbeCheckTaskDto
import fr.tmenier.databases.probes.dtos.StoreProbeCheckTaskDto
import fr.tmenier.databases.probes.entities.ProbeCheckTaskEntity
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.mappers.ProbeCheckTaskMapper
import fr.tmenier.databases.probes.model.ImmediateCheckDecision
import fr.tmenier.databases.probes.model.ImmediateCheckOutcome
import fr.tmenier.databases.probes.model.ImmediateCheckPolicy
import fr.tmenier.databases.probes.model.QueueJobStatus
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import jakarta.transaction.Transactional
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.math.max

@ApplicationScoped
class ProbeCheckTaskRepository(
    private val em: EntityManager,
    private val advisoryLockRepository: AdvisoryLockRepository,
) : PanacheRepositoryBase<ProbeCheckTaskEntity, UUID> {
    @Transactional
    fun ensureScheduledProbeChecks(
        defaultRegion: String,
        now: Instant = Instant.now(),
        limit: Int = 50,
    ): Int {
        if (!advisoryLockRepository.tryLock(AdvisoryLockRepository.PROBE_SCHEDULER)) return 0

        val probes = lockProbesWithoutActiveTask(limit)
        var enqueued = 0

        probes.forEach { probe ->
            val scheduledAt = nextUnprocessedSchedule(probe, now)
            val configuredRegion = probe.regionsOrder.firstOrNull()?.asText()
            val inserted =
                insertFirstAttemptIfNoActiveJob(
                    probeId = probe.id,
                    region = configuredRegion ?: defaultRegion,
                    scheduledAt = scheduledAt,
                )
            if (inserted) {
                advanceAbsoluteSchedule(probe, scheduledAt, now)
                enqueued++
            }
        }

        return enqueued
    }

    @Transactional
    fun claimPendingTasks(
        region: String,
        workerId: String,
        limit: Int,
        leaseDuration: Duration,
    ): List<ProbeCheckTaskDto> {
        if (limit <= 0) return emptyList()

        @Suppress("UNCHECKED_CAST")
        val ids =
            em
                .createNativeQuery(
                    """
                UPDATE probe_check_jobs
                SET status = 'LEASED',
                    lease_owner = :workerId,
                    lease_until = now() + make_interval(secs => :leaseSeconds),
                    delivery_attempts = delivery_attempts +
                        CASE WHEN status = 'LEASED' THEN 1 ELSE 0 END
                WHERE id IN (
                    SELECT id
                    FROM probe_check_jobs
                    WHERE (
                          region = :region
                          OR NOT EXISTS (
                              SELECT 1
                              FROM worker_heartbeats h
                              WHERE h.region = probe_check_jobs.region
                                AND h.last_seen_at > now() - make_interval(secs => :activeWindowSeconds)
                          )
                      )
                      AND available_at <= now()
                      AND delivery_attempts < max_delivery_attempts
                      AND (
                          status = 'PENDING'
                          OR (
                              status = 'LEASED'
                              AND lease_until < now()
                              AND delivery_attempts + 1 < max_delivery_attempts
                          )
                      )
                    ORDER BY available_at, scheduled_at, created_at
                    FOR UPDATE SKIP LOCKED
                    LIMIT :limit
                )
                RETURNING id
                """,
                ).setParameter("workerId", workerId)
                .setParameter("leaseSeconds", leaseDuration.seconds)
                .setParameter("region", region)
                .setParameter("activeWindowSeconds", WorkerHeartbeatRepository.ACTIVE_WINDOW.seconds)
                .setParameter("limit", limit)
                .resultList as List<UUID>

        if (ids.isEmpty()) return emptyList()
        return find("id in ?1", ids)
            .list()
            .sortedWith(compareBy<ProbeCheckTaskEntity> { it.scheduledAt }.thenBy { it.createdAt })
            .map(ProbeCheckTaskMapper::toDto)
    }

    fun findByIdForUpdate(id: UUID): ProbeCheckTaskEntity? = em.find(ProbeCheckTaskEntity::class.java, id, LockModeType.PESSIMISTIC_WRITE)

    fun store(probeCheckTask: StoreProbeCheckTaskDto): ProbeCheckTaskEntity = storeEntity(probeCheckTask)

    fun deleteTask(task: ProbeCheckTaskEntity) {
        em.remove(task)
        em.flush()
    }

    @Transactional
    fun markTechnicalFailure(
        taskId: UUID,
        workerId: String,
        message: String,
        now: Instant = Instant.now(),
    ): QueueJobStatus? {
        val task = findByIdForUpdate(taskId) ?: return null
        if (task.status != QueueJobStatus.LEASED || task.claimedBy != workerId) return null
        val probe = em.find(ProbeEntity::class.java, task.probeId)
        if (probe == null || !probe.enabled) {
            deleteTask(task)
            return null
        }

        val nextAttempt = task.deliveryAttempts + 1
        task.deliveryAttempts = nextAttempt
        task.resultMessage = message
        task.claimedBy = null
        task.leaseUntil = null

        if (nextAttempt >= task.maxDeliveryAttempts) {
            task.status = QueueJobStatus.DEAD
            return QueueJobStatus.DEAD
        }

        val backoffSeconds = 5L * (1L shl nextAttempt.coerceAtMost(6))
        task.status = QueueJobStatus.PENDING
        task.availableAt = now.plusSeconds(backoffSeconds)
        return QueueJobStatus.PENDING
    }

    /** @return the number of leased tasks moved to DEAD. */
    @Transactional
    fun deadLetterExpiredLeases(): Int =
        em
            .createNativeQuery(
                """
            UPDATE probe_check_jobs
            SET status = 'DEAD',
                last_error = 'Lease expired after maximum technical delivery attempts',
                lease_owner = NULL,
                lease_until = NULL
            WHERE status = 'LEASED'
              AND lease_until < now()
              AND delivery_attempts + 1 >= max_delivery_attempts
            """,
            ).executeUpdate()

    @Transactional
    fun renewLeases(
        workerId: String,
        leaseDuration: Duration,
        taskIds: Collection<UUID>,
    ) {
        if (taskIds.isEmpty()) return
        em
            .createNativeQuery(
                """
            UPDATE probe_check_jobs
            SET lease_until = now() + make_interval(secs => :leaseSeconds)
            WHERE status = 'LEASED'
              AND lease_owner = :workerId
              AND id IN (:ids)
            """,
            ).setParameter("leaseSeconds", leaseDuration.seconds)
            .setParameter("workerId", workerId)
            .setParameter("ids", taskIds)
            .executeUpdate()
    }

    @Transactional
    fun releaseLeases(
        workerId: String,
        taskIds: Collection<UUID>,
    ): Int {
        if (taskIds.isEmpty()) return 0
        return em
            .createNativeQuery(
                """
            UPDATE probe_check_jobs
            SET status = 'PENDING',
                lease_owner = NULL,
                lease_until = NULL,
                available_at = now()
            WHERE status = 'LEASED'
              AND lease_owner = :workerId
              AND id IN (:ids)
            """,
            ).setParameter("workerId", workerId)
            .setParameter("ids", taskIds)
            .executeUpdate()
    }

    @Transactional
    fun cancelPending(probeId: UUID) {
        delete("probeId = ?1 and status = ?2", probeId, QueueJobStatus.PENDING)
    }

    @Transactional
    fun reschedulePendingRetries(
        probeId: UUID,
        intervalRetrySeconds: Int,
    ) {
        em
            .createNativeQuery(
                """
            UPDATE probe_check_jobs
            SET available_at = greatest(
                now(),
                previous_failed_at + make_interval(secs => :intervalSeconds)
            )
            WHERE probe_id = :probeId
              AND status = 'PENDING'
              AND probe_attempt > 1
              AND previous_failed_at IS NOT NULL
            """,
            ).setParameter("intervalSeconds", intervalRetrySeconds)
            .setParameter("probeId", probeId)
            .executeUpdate()
    }

    @Transactional
    fun requestImmediateCheck(
        probeId: UUID,
        now: Instant = Instant.now(),
    ): ImmediateCheckOutcome {
        val probe =
            em.find(ProbeEntity::class.java, probeId, LockModeType.PESSIMISTIC_WRITE)
                ?: throw IllegalArgumentException("Probe not found")

        val activeJob =
            find(
                "probeId = ?1 and status in ?2",
                probeId,
                listOf(QueueJobStatus.PENDING, QueueJobStatus.LEASED),
            ).firstResult()

        val decision = ImmediateCheckPolicy.decide(probe.enabled, activeJob?.status)

        when (decision) {
            ImmediateCheckDecision.PULL_JOB_FORWARD ->
                if (!pullPendingJobForward(activeJob!!.id, now)) return ImmediateCheckOutcome.ALREADY_RUNNING

            ImmediateCheckDecision.PULL_PROBE_SCHEDULE_FORWARD ->
                probe.nextCheckAt = now

            ImmediateCheckDecision.DO_NOTHING_ALREADY_RUNNING,
            ImmediateCheckDecision.DO_NOTHING_DISABLED,
            -> Unit
        }

        return decision.toOutcome()
    }

    private fun pullPendingJobForward(
        jobId: UUID,
        now: Instant,
    ): Boolean =
        em
            .createNativeQuery(
                """
            UPDATE probe_check_jobs
            SET available_at = :now
            WHERE id = :id
              AND status = 'PENDING'
            """,
            ).setParameter("now", now)
            .setParameter("id", jobId)
            .executeUpdate() == 1

    private fun storeEntity(dto: StoreProbeCheckTaskDto): ProbeCheckTaskEntity {
        val entity =
            ProbeCheckTaskEntity().apply {
                id = UUID.randomUUID()
                probeId = dto.probeId
                region = dto.region
                attemptNumber = dto.attemptNumber
                scheduledAt = dto.scheduleAt
                availableAt = dto.availableAt
                previousFailedAt = dto.previousFailedAt
            }
        em.persist(entity)
        return entity
    }

    private fun insertFirstAttemptIfNoActiveJob(
        probeId: UUID,
        region: String,
        scheduledAt: Instant,
    ): Boolean =
        em
            .createNativeQuery(
                """
            INSERT INTO probe_check_jobs (id, probe_id, region, probe_attempt, status, scheduled_at, available_at)
            VALUES (:id, :probeId, :region, 1, 'PENDING', :scheduledAt, :scheduledAt)
            ON CONFLICT (probe_id) WHERE status IN ('PENDING', 'LEASED') DO NOTHING
            """,
            ).setParameter("id", UUID.randomUUID())
            .setParameter("probeId", probeId)
            .setParameter("region", region)
            .setParameter("scheduledAt", scheduledAt)
            .executeUpdate() == 1

    private fun lockProbesWithoutActiveTask(limit: Int): List<ProbeEntity> {
        @Suppress("UNCHECKED_CAST")
        val ids =
            em
                .createNativeQuery(
                    """
                SELECT p.id
                FROM probes p
                WHERE p.enabled = true
                  AND NOT EXISTS (
                      SELECT 1
                      FROM probe_check_jobs j
                      WHERE j.probe_id = p.id
                        AND j.status IN ('PENDING', 'LEASED')
                  )
                ORDER BY p.next_check_at ASC NULLS FIRST
                FOR UPDATE OF p SKIP LOCKED
                LIMIT :limit
                """,
                ).setParameter("limit", limit)
                .resultList as List<UUID>

        return ids.map { em.find(ProbeEntity::class.java, it) }
    }

    private fun nextUnprocessedSchedule(
        probe: ProbeEntity,
        fallback: Instant,
    ): Instant {
        val intervalSeconds = max(1, probe.interval).toLong()
        val lastRun = probe.lastRun ?: return probe.nextCheckAt ?: fallback
        var scheduledAt = probe.nextCheckAt ?: fallback

        while (!scheduledAt.isAfter(lastRun)) {
            scheduledAt = scheduledAt.plusSeconds(intervalSeconds)
        }

        return scheduledAt
    }

    private fun advanceAbsoluteSchedule(
        probe: ProbeEntity,
        scheduledAt: Instant,
        now: Instant,
    ) {
        val intervalSeconds = max(1, probe.interval).toLong()
        var next = scheduledAt.plusSeconds(intervalSeconds)
        while (!next.isAfter(now)) {
            next = next.plusSeconds(intervalSeconds)
        }
        probe.nextCheckAt = next
    }
}
