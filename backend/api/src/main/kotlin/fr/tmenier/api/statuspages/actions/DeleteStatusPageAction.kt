package fr.tmenier.api.statuspages.actions

import fr.tmenier.api.statuspages.domains.StatusPagesChanged
import fr.tmenier.databases.statuspages.repositories.StatusPageRepository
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
        statusPageRepository.delete(statusPageId)
        statusPagesChanged.fire(StatusPagesChanged())
    }
}
