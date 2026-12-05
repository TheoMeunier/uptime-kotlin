package fr.tmenier.api.incidents.actions

import fr.tmenier.api.incidents.requests.UpdateIncidentNoteRequest
import fr.tmenier.databases.incidents.dtos.IncidentDto
import fr.tmenier.databases.incidents.mappers.IncidentMapper
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class UpdateIncidentNoteAction(
    private val incidentRepository: IncidentRepository,
) {
    @Transactional
    fun execute(
        incidentId: UUID,
        request: UpdateIncidentNoteRequest,
    ): IncidentDto {
        val note = request.note?.trim()?.takeIf { it.isNotEmpty() }
        if (!incidentRepository.updateNote(incidentId, note, Instant.now())) {
            throw NotFoundException("Incident not found")
        }

        val incident = incidentRepository.findById(incidentId) ?: throw NotFoundException("Incident not found")
        return IncidentMapper.toDto(incident)
    }
}
