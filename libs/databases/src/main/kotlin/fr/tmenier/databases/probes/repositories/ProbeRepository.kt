package fr.tmenier.databases.probes.repositories

import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.dtos.ProbeStatusDTO
import fr.tmenier.databases.probes.dtos.ProbeStatusMetrics
import fr.tmenier.databases.probes.dtos.ProbesStatusFingerprint
import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import jakarta.persistence.Tuple
import jakarta.transaction.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class ProbeRepository(
    private val notificationRepository: NotificationRepository,
    private val em: EntityManager,
) : PanacheRepositoryBase<ProbeEntity, UUID> {
    @Transactional
    override fun findById(id: UUID): ProbeEntity? = find("id = ?1", id).firstResult()

    fun findByIdOrNull(id: UUID): ProbeEntity? = find("id = ?1", id).firstResult()

    fun findByIdWithNotificationsOrNull(id: UUID): ProbeEntity? =
        find(
            "SELECT p FROM ProbeEntity p LEFT JOIN FETCH p.notifications WHERE p.id = ?1",
            id,
        ).list().firstOrNull()

    fun findByIdForUpdate(id: UUID): ProbeEntity? = em.find(ProbeEntity::class.java, id, LockModeType.PESSIMISTIC_WRITE)

    fun findByIds(ids: List<UUID>): List<ProbeEntity> = find("id in ?1", ids).list()

    fun getProbesLastHourWithMetrics(
        metrics: Map<UUID, ProbeStatusMetrics>,
        probeIds: Collection<UUID>? = null,
    ): List<ProbeStatusDTO> = findProbesWithLastHourLogs(probeIds).map { ProbeMapper.toStatusDto(it, metrics[it.id]) }

    private fun findProbesWithLastHourLogs(probeIds: Collection<UUID>?): List<ProbeEntity> {
        if (probeIds?.isEmpty() == true) return emptyList()

        val since = Instant.now().minus(1, ChronoUnit.HOURS)
        val scope = if (probeIds == null) "" else "AND p.id IN ?2 "
        val params: Array<Any> = if (probeIds == null) arrayOf(since) else arrayOf(since, probeIds)

        return find(
            "SELECT DISTINCT p FROM ProbeEntity p JOIN FETCH p.probesMonitorLogs pml WHERE pml.runAt > ?1 AND p.enabled = true ${scope}ORDER BY p.name ASC",
            *params,
        ).list().sortedWith(ProbeNameOrder.by { it.name })
    }

    fun findEnabledIds(probeIds: Collection<UUID>? = null): List<UUID> {
        if (probeIds?.isEmpty() == true) return emptyList()

        return em
            .createQuery(
                "SELECT p.id FROM ProbeEntity p WHERE p.enabled = true${if (probeIds == null) "" else " AND p.id IN :probeIds"}",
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
                    FROM ProbeEntity p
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
                    FROM ProbeMonitorLogEntity pml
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

    fun getAll(): List<ProbeEntity> = listAll().sortedWith(ProbeNameOrder.by { it.name })

    fun attach(
        notifications: List<UUID>,
        probe: ProbeEntity,
    ) {
        val notificationsEntities = notificationRepository.findByIds(notifications)
        probe.notifications.addAll(notificationsEntities)
    }

    fun delete(probeId: UUID): Boolean = delete("id = ?1", probeId) > 0

    fun save(
        dto: StoreProbeDto,
        notifications: List<UUID>,
    ) {
        val entity = ProbeMapper.toEntity(dto)
        attach(notifications, entity)
        entity.persist()
    }

    fun replaceNotifications(
        probe: ProbeEntity,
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
