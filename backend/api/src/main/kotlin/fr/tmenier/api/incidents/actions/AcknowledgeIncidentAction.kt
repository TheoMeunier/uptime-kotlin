package fr.tmenier.api.incidents.actions

import fr.tmenier.databases.incidents.dtos.IncidentDto
import fr.tmenier.databases.incidents.mappers.IncidentMapper
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.platform.web.ApiException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class AcknowledgeIncidentAction(
    private val incidentRepository: IncidentRepository,
) {
    @Transactional
    fun execute(
        incidentId: UUID,
        userId: UUID?,
    ): IncidentDto {
        incidentRepository.acknowledge(incidentId, userId, Instant.now())

        val incident = incidentRepository.findById(incidentId) ?: throw NotFoundException("Incident not found")
        if (incident.acknowledgedAt == null) {
            throw ApiException(INCIDENT_CLOSED, "A resolved incident can no longer be acknowledged.", Response.Status.CONFLICT)
        }

        return IncidentMapper.toDto(incident)
    }

    companion object {
        const val INCIDENT_CLOSED = "INCIDENT_CLOSED"
    }
}
