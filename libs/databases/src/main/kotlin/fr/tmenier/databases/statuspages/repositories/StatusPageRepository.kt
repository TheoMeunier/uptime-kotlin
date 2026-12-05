package fr.tmenier.databases.statuspages.repositories

import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.statuspages.dtos.SaveStatusPageDto
import fr.tmenier.databases.statuspages.dtos.SaveStatusPageGroupDto
import fr.tmenier.databases.statuspages.entities.StatusPageEntity
import fr.tmenier.databases.statuspages.entities.StatusPageGroupEntity
import fr.tmenier.platform.web.NotFoundException
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import io.quarkus.panache.common.Sort
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class StatusPageRepository(
    private val probeRepository: ProbeRepository,
    private val em: EntityManager,
) : PanacheRepositoryBase<StatusPageEntity, UUID> {
    override fun findById(id: UUID): StatusPageEntity = find("id = ?1", id).firstResult() ?: throw NotFoundException("Status page not found: $id")

    fun findBySlug(slug: String): StatusPageEntity? = find("slug = ?1", slug).firstResult()

    /** `null` when no page has this slug. */
    fun isPrivateBySlug(slug: String): Boolean? =
        em
            .createQuery("SELECT p.isPrivate FROM StatusPageEntity p WHERE p.slug = :slug", Boolean::class.javaObjectType)
            .setParameter("slug", slug)
            .resultList
            .firstOrNull()

    fun findPrivateOnlyProbeIds(): Set<UUID> =
        em
            .createQuery(
                """
                SELECT DISTINCT probe.id FROM StatusPageGroupEntity g JOIN g.probes probe
                WHERE g.statusPage.isPrivate = true
                AND probe.id NOT IN (
                    SELECT p2.id FROM StatusPageGroupEntity g2 JOIN g2.probes p2
                    WHERE g2.statusPage.isPrivate = false
                )
                """.trimIndent(),
                UUID::class.java,
            ).resultList
            .toSet()

    fun getAll(): List<StatusPageEntity> = findAll(Sort.by("title")).list()

    fun isSlugTaken(
        slug: String,
        excludingId: UUID?,
    ): Boolean =
        if (excludingId == null) {
            count("slug = ?1", slug) > 0
        } else {
            count("slug = ?1 and id <> ?2", slug, excludingId) > 0
        }

    fun isCustomDomainTaken(
        domain: String,
        excludingId: UUID?,
    ): Boolean =
        if (excludingId == null) {
            count("customDomain = ?1", domain) > 0
        } else {
            count("customDomain = ?1 and id <> ?2", domain, excludingId) > 0
        }

    /** Custom domain → slug, for every page that has one. */
    fun findCustomDomains(): Map<String, String> =
        em
            .createQuery(
                "SELECT p.customDomain, p.slug FROM StatusPageEntity p WHERE p.customDomain IS NOT NULL",
                Array<Any>::class.java,
            ).resultList
            .associate { row -> row[0] as String to row[1] as String }

    fun save(dto: SaveStatusPageDto): StatusPageEntity {
        val entity =
            StatusPageEntity().apply {
                id = dto.id
                slug = dto.slug
                title = dto.title
                description = dto.description
                defaultLayout = dto.defaultLayout
                uptimePeriod = dto.uptimePeriod
                isPrivate = dto.isPrivate
                customDomain = dto.customDomain
            }

        replaceGroups(entity, dto.groups)
        entity.persist()

        return entity
    }

    fun update(dto: SaveStatusPageDto): StatusPageEntity {
        val entity = findById(dto.id)
        entity.slug = dto.slug
        entity.title = dto.title
        entity.description = dto.description
        entity.defaultLayout = dto.defaultLayout
        entity.uptimePeriod = dto.uptimePeriod
        entity.isPrivate = dto.isPrivate
        entity.customDomain = dto.customDomain
        entity.updatedAt = Instant.now()

        replaceGroups(entity, dto.groups)
        entity.persist()

        return entity
    }

    private fun replaceGroups(
        page: StatusPageEntity,
        groups: List<SaveStatusPageGroupDto>,
    ) {
        page.groups.clear()

        val probeIds = groups.flatMap { it.probeIds }.distinct()
        val probesById =
            if (probeIds.isEmpty()) emptyMap() else probeRepository.findByIds(probeIds).associateBy { it.id }

        groups.forEachIndexed { index, group ->
            page.groups.add(
                StatusPageGroupEntity().apply {
                    id = UUID.randomUUID()
                    statusPage = page
                    name = group.name
                    position = index
                    probes.addAll(group.probeIds.mapNotNull { probesById[it] })
                },
            )
        }
    }

    fun delete(id: UUID): Boolean = delete("id = ?1", id) > 0
}
