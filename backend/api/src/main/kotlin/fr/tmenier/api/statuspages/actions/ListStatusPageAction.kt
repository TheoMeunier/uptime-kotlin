package fr.tmenier.api.statuspages.actions

import fr.tmenier.databases.probes.dtos.ProbeStatusDTO
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.statuspages.dtos.PublicStatusPageDto
import fr.tmenier.databases.statuspages.dtos.PublicStatusPageGroupDto
import fr.tmenier.databases.statuspages.dtos.StatusPageDto
import fr.tmenier.databases.statuspages.dtos.StatusPageGroupDto
import fr.tmenier.databases.statuspages.dtos.StatusPageListItemDto
import fr.tmenier.databases.statuspages.entities.StatusPageEntity
import fr.tmenier.databases.statuspages.repositories.StatusPageRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class ListStatusPageAction(
    private val statusPageRepository: StatusPageRepository,
) {
    @Transactional
    fun execute(): List<StatusPageListItemDto> =
        statusPageRepository.getAll().map { page ->
            StatusPageListItemDto(
                id = page.id,
                slug = page.slug,
                title = page.title,
                description = page.description,
                defaultLayout = page.defaultLayout,
                uptimePeriod = page.uptimePeriod,
                isPrivate = page.isPrivate,
                groupCount = page.groups.size,
                probeCount = page.groups.sumOf { it.orderedProbes().size },
                updatedAt = page.updatedAt,
                customDomain = page.customDomain,
            )
        }

    @Transactional
    fun show(statusPageId: UUID): StatusPageDto {
        val page = statusPageRepository.findById(statusPageId)

        return StatusPageDto(
            id = page.id,
            slug = page.slug,
            title = page.title,
            description = page.description,
            defaultLayout = page.defaultLayout,
            uptimePeriod = page.uptimePeriod,
            isPrivate = page.isPrivate,
            groups =
                page.groups.map { group ->
                    StatusPageGroupDto(
                        name = group.name,
                        probes = group.orderedProbes().map { ProbeMapper.toProbeListDto(it) },
                    )
                },
            createdAt = page.createdAt,
            updatedAt = page.updatedAt,
            customDomain = page.customDomain,
        )
    }

    @Transactional
    fun version(slug: String): Instant = findPublished(slug).updatedAt

    @Transactional
    fun arrange(
        slug: String,
        snapshot: (Set<UUID>) -> List<ProbeStatusDTO>,
    ): PublicStatusPageDto {
        val page = findPublished(slug)
        val probeIds = page.groups.flatMap { it.orderedProbes() }.mapTo(mutableSetOf()) { it.id }
        val byProbe = snapshot(probeIds).associateBy { it.probe.id }

        return PublicStatusPageDto(
            slug = page.slug,
            title = page.title,
            description = page.description,
            defaultLayout = page.defaultLayout,
            uptimePeriod = page.uptimePeriod,
            isPrivate = page.isPrivate,
            groups =
                page.groups.map { group ->
                    PublicStatusPageGroupDto(
                        name = group.name,
                        items = group.orderedProbes().mapNotNull { byProbe[it.id] },
                    )
                },
        )
    }

    private fun findPublished(slug: String): StatusPageEntity = statusPageRepository.findBySlug(slug) ?: throw NotFoundException("Status page not found: $slug")
}
