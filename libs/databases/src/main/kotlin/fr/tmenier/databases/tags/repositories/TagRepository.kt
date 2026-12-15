package fr.tmenier.databases.tags.repositories

import fr.tmenier.databases.tags.dtos.SaveTagDto
import fr.tmenier.databases.tags.entities.TagEntity
import fr.tmenier.platform.web.BadRequestException
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import jakarta.persistence.Tuple
import java.util.UUID

/**
 * The links are written with targeted SQL, never through `ProbeEntity.tags`: saving a probe entity
 * rewrites every column, and would undo the status a worker is writing at the same moment.
 */
@ApplicationScoped
class TagRepository(
    private val em: EntityManager,
) : PanacheRepositoryBase<TagEntity, UUID> {
    fun findByIdOrNull(id: UUID): TagEntity? = find("id = ?1", id).firstResult()

    fun getAll(): List<TagEntity> = find("ORDER BY lower(name)").list()

    fun findByName(name: String): TagEntity? = find("lower(name) = lower(?1)", name).firstResult()

    fun save(dto: SaveTagDto) {
        val entity = TagEntity()
        entity.id = dto.id
        entity.name = dto.name
        entity.color = dto.color
        entity.persist()
    }

    fun update(dto: SaveTagDto): Boolean {
        val entity = findByIdOrNull(dto.id) ?: return false
        entity.name = dto.name
        entity.color = dto.color
        entity.persist()
        return true
    }

    fun delete(id: UUID): Boolean = delete("id = ?1", id) > 0

    fun tagIdsByProbe(): Map<UUID, List<UUID>> = grouped("SELECT p.id, t.id FROM ProbeEntity p JOIN p.tags t ORDER BY t.name")

    fun tagIdsByMaintenance(): Map<UUID, List<UUID>> = grouped("SELECT w.id, t.id FROM MaintenanceWindowEntity w JOIN w.tags t ORDER BY t.name")

    fun tagIdsByNotification(): Map<UUID, List<UUID>> = grouped("SELECT c.id, t.id FROM NotificationsChannelEntity c JOIN c.tags t ORDER BY t.name")

    fun probeIdsByTag(): Map<UUID, List<UUID>> = grouped("SELECT t.id, p.id FROM ProbeEntity p JOIN p.tags t")

    fun maintenanceTitlesByTag(): Map<UUID, List<String>> = grouped("SELECT t.id, w.title FROM MaintenanceWindowEntity w JOIN w.tags t ORDER BY w.title")

    fun notificationNamesByTag(): Map<UUID, List<String>> = grouped("SELECT t.id, c.name FROM NotificationsChannelEntity c JOIN c.tags t ORDER BY c.name")

    fun assignToProbe(
        probeId: UUID,
        tagIds: Collection<UUID>,
    ) = replaceTags("probe_tags", "probe_id", probeId, tagIds)

    fun assignToMaintenance(
        windowId: UUID,
        tagIds: Collection<UUID>,
    ) = replaceTags("maintenance_window_tags", "maintenance_window_id", windowId, tagIds)

    fun assignToNotification(
        channelId: UUID,
        tagIds: Collection<UUID>,
    ) = replaceTags("notifications_channel_tags", "notification_channel_id", channelId, tagIds)

    fun replaceProbes(
        tagId: UUID,
        probeIds: Collection<UUID>,
    ) {
        em.createNativeQuery("DELETE FROM probe_tags WHERE tag_id = :tag").setParameter("tag", tagId).executeUpdate()
        if (probeIds.isEmpty()) return

        em
            .createNativeQuery("INSERT INTO probe_tags (probe_id, tag_id) SELECT p.id, :tag FROM probes p WHERE p.id IN (:probes)")
            .setParameter("tag", tagId)
            .setParameter("probes", probeIds.toSet())
            .executeUpdate()
    }

    /** [table] and [ownerColumn] are constants of this class, never user input. */
    private fun replaceTags(
        table: String,
        ownerColumn: String,
        ownerId: UUID,
        tagIds: Collection<UUID>,
    ) {
        val wanted = tagIds.toSet()
        requireKnown(wanted)

        em.createNativeQuery("DELETE FROM $table WHERE $ownerColumn = :owner").setParameter("owner", ownerId).executeUpdate()
        if (wanted.isEmpty()) return

        em
            .createNativeQuery("INSERT INTO $table ($ownerColumn, tag_id) SELECT :owner, t.id FROM tags t WHERE t.id IN (:tags)")
            .setParameter("owner", ownerId)
            .setParameter("tags", wanted)
            .executeUpdate()
    }

    private fun requireKnown(ids: Set<UUID>) {
        if (ids.isEmpty()) return
        if (count("id IN ?1", ids) != ids.size.toLong()) throw BadRequestException("Unknown tag")
    }

    private inline fun <reified V> grouped(query: String): Map<UUID, List<V>> =
        em
            .createQuery(query, Tuple::class.java)
            .resultList
            .groupBy({ it[0] as UUID }, { it[1] as V })
}
