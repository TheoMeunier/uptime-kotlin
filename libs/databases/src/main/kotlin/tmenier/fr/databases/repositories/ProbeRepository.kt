package tmenier.fr.databases.repositories

import fr.tmenier.databases.notifications.repositories.NotificationRepository
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import jakarta.persistence.Tuple
import jakarta.transaction.Transactional
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.databases.dtos.ProbeStatusDTO
import tmenier.fr.databases.dtos.ProbeStatusMetrics
import tmenier.fr.databases.dtos.ProbesStatusFingerprint
import tmenier.fr.databases.dtos.StoreProbeDto
import tmenier.fr.databases.entities.ProbesEntity
import tmenier.fr.databases.mappers.ProbeMapper
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class ProbeRepository(
    private val notificationRepository: NotificationRepository,
    private val em: EntityManager,
) : PanacheRepositoryBase<ProbesEntity, UUID> {
    @Transactional
    override fun findById(id: UUID): ProbesEntity? = find("id = ?1", id).firstResult()

    fun findByIdOrNull(id: UUID): ProbesEntity? = find("id = ?1", id).firstResult()

    fun findByIdWithNotificationsOrNull(id: UUID): ProbesEntity? =
        find(
            "SELECT p FROM ProbesEntity p LEFT JOIN FETCH p.notifications WHERE p.id = ?1",
            id,
        ).firstResult()

    fun findByIdForUpdate(id: UUID): ProbesEntity? = em.find(ProbesEntity::class.java, id, LockModeType.PESSIMISTIC_WRITE)

    fun findByIds(ids: List<UUID>): List<ProbesEntity> = find("id in ?1", ids).list()

    fun getProbesLastHourWithMetrics(
        metrics: Map<UUID, ProbeStatusMetrics>,
        probeIds: Collection<UUID>? = null,
    ): List<ProbeStatusDTO> = findProbesWithLastHourLogs(probeIds).map { ProbeMapper.toStatusDto(it, metrics[it.id]) }

    private fun findProbesWithLastHourLogs(probeIds: Collection<UUID>?): List<ProbesEntity> {
        if (probeIds?.isEmpty() == true) return emptyList()

        val since = Instant.now().minus(1, ChronoUnit.HOURS)
        val scope = if (probeIds == null) "" else "AND p.id IN ?2 "
        val params: Array<Any> = if (probeIds == null) arrayOf(since) else arrayOf(since, probeIds)

        return find(
            "SELECT DISTINCT p FROM ProbesEntity p JOIN FETCH p.probesMonitorLogs pml WHERE pml.runAt > ?1 AND p.enabled = true ${scope}ORDER BY p.name ASC",
            *params,
        ).list().sortedWith(ProbeNameOrder.by { it.name })
    }

    fun findEnabledIds(probeIds: Collection<UUID>? = null): List<UUID> {
        if (probeIds?.isEmpty() == true) return emptyList()

        return em
            .createQuery(
                "SELECT p.id FROM ProbesEntity p WHERE p.enabled = true${if (probeIds == null) "" else " AND p.id IN :probeIds"}",
                UUID::class.java,
            ).apply { if (probeIds != null) setParameter("probeIds", probeIds) }
            .resultList
    }

    fun getStatusFingerprint(since: Instant): ProbesStatusFingerprint {
        val probes =
            em
                .createQuery(
                    """
                    SELECT COUNT(p.id),
                      SUM(CASE WHEN p.status = :failure THEN 1 ELSE 0 END),
                      MAX(p.updatedAt)
                    FROM ProbesEntity p
                    WHERE p.enabled = true
                    """.trimIndent(),
                    Tuple::class.java,
                ).setParameter("failure", ProbeMonitorLogStatus.FAILURE)
                .singleResult

        val logs =
            em
                .createQuery(
                    """
                    SELECT COUNT(pml.id), MAX(pml.runAt)
                    FROM ProbesMonitorsLogEntity pml
                    WHERE pml.probe.enabled = true AND pml.runAt > :since
                    """.trimIndent(),
                    Tuple::class.java,
                ).setParameter("since", since)
                .singleResult

        return ProbesStatusFingerprint(
            enabledProbes = asLong(probes[0]),
            failingProbes = asLong(probes[1]),
            lastProbeUpdateAt = probes[2] as Instant?,
            logsInWindow = asLong(logs[0]),
            lastLogAt = logs[1] as Instant?,
        )
    }

    private fun asLong(value: Any?): Long = ((value as Number?) ?: 0L).toLong()

    fun getActiveProbes(): List<ProbeDTO> = find("enabled = ?1 ORDER BY name ASC", true).list().map { ProbeMapper.toDto(it) }

    fun getAll(): List<ProbesEntity> = listAll().sortedWith(ProbeNameOrder.by { it.name })

    fun attach(
        notifications: List<UUID>,
        probe: ProbesEntity,
    ) {
        val notificationsEntities = notificationRepository.findByIds(notifications)
        probe.notifications.addAll(notificationsEntities)
    }

    fun delete(probeId: UUID) = delete("id = ?1", probeId)

    fun save(
        dto: StoreProbeDto,
        notifications: List<UUID>,
    ) {
        val entity = ProbeMapper.toEntity(dto)
        attach(notifications, entity)
        entity.persist()
    }

    fun replaceNotifications(
        probe: ProbesEntity,
        notifications: List<UUID>,
    ) {
        probe.notifications.clear()
        attach(notifications, probe)
    }

    fun updateStatus(
        probeId: UUID,
        status: ProbeMonitorLogStatus,
    ): Boolean {
        val entity = findById(probeId) ?: return false
        entity.status = status
        entity.updatedAt = Instant.now()
        entity.persist()
        return true
    }
}
