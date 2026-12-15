package fr.tmenier.databases.notifications.repositories

import fr.tmenier.databases.notifications.dtos.NotificationDto
import fr.tmenier.databases.notifications.entities.NotificationsChannelEntity
import fr.tmenier.databases.notifications.mappers.NotificationContentMapper
import fr.tmenier.databases.notifications.mappers.NotificationMapper
import fr.tmenier.platform.web.NotFoundException
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class NotificationRepository : PanacheRepositoryBase<NotificationsChannelEntity, UUID> {
    override fun findById(id: UUID): NotificationsChannelEntity =
        find("id = ?1", id).firstResult() ?: throw NotFoundException("Notification channel not found: $id")

    fun findByIds(ids: List<UUID>): List<NotificationsChannelEntity> = if (ids.isEmpty()) findDefaults() else find("id in ?1 OR isDefault", ids).list()

    fun findDefaults(): List<NotificationsChannelEntity> = find("isDefault", true).list()

    fun findForProbe(probeId: UUID): List<NotificationsChannelEntity> =
        find(
            """
            SELECT c FROM NotificationsChannelEntity c
            WHERE c.id IN (SELECT n.id FROM ProbeEntity p JOIN p.notifications n WHERE p.id = ?1)
               OR c.id IN (
                   SELECT tagged.id
                   FROM NotificationsChannelEntity tagged
                   JOIN tagged.tags channelTag
                   WHERE channelTag.id IN (SELECT probeTag.id FROM ProbeEntity q JOIN q.tags probeTag WHERE q.id = ?1)
               )
            """.trimIndent(),
            probeId,
        ).list()

    fun hasDefault(): Boolean = count("isDefault", true) > 0

    fun getAll(): List<NotificationsChannelEntity> = findAll().list()

    fun save(dto: NotificationDto) {
        val entity = NotificationMapper.toEntity(dto)
        entity.persist()
    }

    fun update(dto: NotificationDto) {
        val entity = findById(dto.id)
        entity.name = dto.name
        entity.type = dto.type
        entity.isDefault = dto.isDefault
        entity.content = NotificationContentMapper.toEntity(dto.content).first
        entity.persist()
    }

    fun delete(id: UUID): Boolean = delete("id = ?1", id) > 0
}
