package fr.tmenier.databases.maintenances.repositories

import fr.tmenier.databases.maintenances.dtos.SaveMaintenanceWindowDto
import fr.tmenier.databases.maintenances.entities.MaintenanceWindowEntity
import fr.tmenier.databases.maintenances.mappers.MaintenanceMapper
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.web.NotFoundException
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import jakarta.persistence.Tuple
import java.util.UUID

@ApplicationScoped
class MaintenanceWindowRepository(
    private val probeRepository: ProbeRepository,
    private val em: EntityManager,
) : PanacheRepositoryBase<MaintenanceWindowEntity, UUID> {
    override fun findById(id: UUID): MaintenanceWindowEntity = find("id = ?1", id).firstResult() ?: throw NotFoundException("Maintenance window not found: $id")

    fun findByIdOrNull(id: UUID): MaintenanceWindowEntity? = find("id = ?1", id).firstResult()

    fun getAll(): List<MaintenanceWindowEntity> =
        em
            .createQuery(
                """
                SELECT DISTINCT w
                FROM MaintenanceWindowEntity w
                LEFT JOIN FETCH w.probes
                ORDER BY w.startsAt DESC
                """.trimIndent(),
                MaintenanceWindowEntity::class.java,
            ).resultList

    /** Windows covering nothing yet are kept: a probe may get one of their tags tomorrow. */
    fun findMaterialisable(): List<MaintenanceWindowEntity> = find("active", true).list()

    fun countTargets(): Map<UUID, Int> =
        em
            .createQuery(
                "SELECT target.link.windowId, COUNT(target.link.probeId) FROM MaintenanceTargetEntity target GROUP BY target.link.windowId",
                Tuple::class.java,
            ).resultList
            .associate { it[0] as UUID to (it[1] as Number).toInt() }

    fun findTargets(windowId: UUID): List<ProbeEntity> =
        em
            .createQuery(
                """
                SELECT p
                FROM ProbeEntity p
                WHERE p.id IN (SELECT target.link.probeId FROM MaintenanceTargetEntity target WHERE target.link.windowId = :windowId)
                """.trimIndent(),
                ProbeEntity::class.java,
            ).setParameter("windowId", windowId)
            .resultList

    fun findByProbe(probeId: UUID): List<MaintenanceWindowEntity> =
        em
            .createQuery(
                """
                SELECT DISTINCT w
                FROM MaintenanceWindowEntity w
                JOIN MaintenanceTargetEntity target ON target.link.windowId = w.id
                WHERE target.link.probeId = :probeId
                ORDER BY w.startsAt DESC
                """.trimIndent(),
                MaintenanceWindowEntity::class.java,
            ).setParameter("probeId", probeId)
            .resultList

    fun save(
        dto: SaveMaintenanceWindowDto,
        probeIds: List<UUID>,
    ): MaintenanceWindowEntity {
        val entity = MaintenanceMapper.toEntity(dto)
        attach(probeIds, entity)
        entity.persist()

        return entity
    }

    fun update(
        dto: SaveMaintenanceWindowDto,
        probeIds: List<UUID>,
    ): MaintenanceWindowEntity {
        val entity = findById(dto.id)
        entity.title = dto.title
        entity.description = dto.description
        entity.startsAt = dto.startsAt
        entity.durationSeconds = dto.durationSeconds
        entity.recurrence = dto.recurrence
        entity.recurrenceUntil = dto.recurrenceUntil
        entity.timezone = dto.timezone
        entity.active = dto.active
        entity.isPublic = dto.isPublic

        entity.probes.clear()
        attach(probeIds, entity)
        entity.persist()

        return entity
    }

    fun attach(
        probeIds: List<UUID>,
        window: MaintenanceWindowEntity,
    ) {
        if (probeIds.isEmpty()) return

        window.probes.addAll(probeRepository.findByIds(probeIds))
    }

    fun delete(windowId: UUID): Boolean = delete("id = ?1", windowId) > 0
}
