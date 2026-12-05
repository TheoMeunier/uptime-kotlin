package fr.tmenier.api.statuspages.actions

import fr.tmenier.api.statuspages.domains.StatusPagesChanged
import fr.tmenier.databases.statuspages.repositories.StatusPageRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Event
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class DeleteStatusPageAction(
    private val statusPageRepository: StatusPageRepository,
    private val statusPagesChanged: Event<StatusPagesChanged>,
) {
    @Transactional
    fun execute(statusPageId: UUID) {
        if (!statusPageRepository.delete(statusPageId)) {
            throw NotFoundException("Status page not found")
        }

        statusPagesChanged.fire(StatusPagesChanged())
    }
}
