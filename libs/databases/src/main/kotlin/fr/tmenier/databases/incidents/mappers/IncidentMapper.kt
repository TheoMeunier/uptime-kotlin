package fr.tmenier.databases.incidents.mappers

import fr.tmenier.databases.incidents.dtos.IncidentDto
import fr.tmenier.databases.incidents.dtos.IncidentPeriodDto
import fr.tmenier.databases.incidents.entities.IncidentEntity

object IncidentMapper {
    fun toDto(entity: IncidentEntity): IncidentDto =
        IncidentDto(
            id = entity.id,
            probeId = entity.probe.id,
            probeName = entity.probe.name,
            startedAt = entity.startedAt,
            confirmedAt = entity.confirmedAt,
            endedAt = entity.endedAt,
            durationSeconds = entity.durationSeconds,
            openingMessage = entity.openingMessage,
            closedReason = entity.closedReason,
            acknowledgedAt = entity.acknowledgedAt,
            note = entity.note,
            noteUpdatedAt = entity.noteUpdatedAt,
        )

    fun toPeriodDto(entity: IncidentEntity): IncidentPeriodDto =
        IncidentPeriodDto(
            id = entity.id,
            startedAt = entity.startedAt,
            endedAt = entity.endedAt,
        )
}
