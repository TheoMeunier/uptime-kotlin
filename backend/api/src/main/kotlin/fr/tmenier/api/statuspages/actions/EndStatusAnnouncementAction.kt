package fr.tmenier.api.statuspages.actions

import fr.tmenier.databases.statuspages.dtos.StatusAnnouncementDto
import fr.tmenier.databases.statuspages.model.AnnouncementState
import fr.tmenier.databases.statuspages.repositories.StatusAnnouncementRepository
import fr.tmenier.platform.web.ApiException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@ApplicationScoped
class EndStatusAnnouncementAction(
    private val statusAnnouncementRepository: StatusAnnouncementRepository,
) {
    @Transactional
    fun execute(
        announcementId: UUID,
        now: Instant = Instant.now().truncatedTo(ChronoUnit.SECONDS),
    ): StatusAnnouncementDto {
        statusAnnouncementRepository.end(announcementId, now)

        val announcement = statusAnnouncementRepository.findById(announcementId)

        if (announcement.stateAt(now) == AnnouncementState.SCHEDULED) {
            throw ApiException(
                ANNOUNCEMENT_NOT_STARTED,
                "A scheduled announcement cannot be ended; edit or delete it instead.",
                Response.Status.CONFLICT,
            )
        }

        return ListStatusAnnouncementAction.toDto(announcement, now)
    }

    companion object {
        const val ANNOUNCEMENT_NOT_STARTED = "ANNOUNCEMENT_NOT_STARTED"
    }
}
