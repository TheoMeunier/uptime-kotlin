package fr.tmenier.api.statuspages.actions

import fr.tmenier.api.statuspages.requests.SaveStatusAnnouncementRequest
import fr.tmenier.databases.statuspages.dtos.SaveStatusAnnouncementDto
import fr.tmenier.databases.statuspages.repositories.StatusAnnouncementRepository
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class SaveStatusAnnouncementAction(
    private val statusAnnouncementRepository: StatusAnnouncementRepository,
) {
    @Transactional
    fun execute(
        payload: SaveStatusAnnouncementRequest,
        announcementId: UUID? = null,
        now: Instant = Instant.now(),
    ): UUID {
        val current = announcementId?.let(statusAnnouncementRepository::findById)
        val startsAt = (payload.startsAt ?: current?.startsAt ?: now).truncatedTo(ChronoUnit.SECONDS)
        val endsAt = payload.endsAt?.truncatedTo(ChronoUnit.SECONDS)

        if (endsAt != null && !endsAt.isAfter(startsAt)) {
            throw BadRequestException("The end of an announcement must come after its start")
        }

        val pageIds = payload.statusPageIds.toSet()
        if (!payload.showOnGlobal && pageIds.isEmpty()) {
            throw BadRequestException("Choose at least one status page for the announcement")
        }

        val dto =
            SaveStatusAnnouncementDto(
                id = announcementId ?: UUID.randomUUID(),
                title = payload.title.trim(),
                body = payload.body?.trim()?.ifEmpty { null },
                severity = payload.severity,
                startsAt = startsAt,
                endsAt = endsAt,
                showOnGlobal = payload.showOnGlobal,
                statusPageIds = pageIds,
            )

        if (current != null) statusAnnouncementRepository.update(dto) else statusAnnouncementRepository.save(dto)

        return dto.id
    }
}
