package fr.tmenier.databases.maintenances.mappers

import fr.tmenier.databases.maintenances.dtos.MaintenanceOccurrenceDto
import fr.tmenier.databases.maintenances.dtos.MaintenanceWindowDto
import fr.tmenier.databases.maintenances.dtos.MaintenanceWindowListDto
import fr.tmenier.databases.maintenances.dtos.SaveMaintenanceWindowDto
import fr.tmenier.databases.maintenances.entities.MaintenanceOccurrenceEntity
import fr.tmenier.databases.maintenances.entities.MaintenanceWindowEntity
import fr.tmenier.databases.probes.entities.ProbeEntity
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.repositories.ProbeNameOrder
import java.util.UUID

object MaintenanceMapper {
    fun toEntity(dto: SaveMaintenanceWindowDto): MaintenanceWindowEntity =
        MaintenanceWindowEntity().apply {
            id = dto.id
            title = dto.title
            description = dto.description
            startsAt = dto.startsAt
            durationSeconds = dto.durationSeconds
            recurrence = dto.recurrence
            recurrenceUntil = dto.recurrenceUntil
            timezone = dto.timezone
            active = dto.active
            isPublic = dto.isPublic
        }

    fun toOccurrenceDto(entity: MaintenanceOccurrenceEntity): MaintenanceOccurrenceDto =
        MaintenanceOccurrenceDto(
            id = entity.id,
            startsAt = entity.startsAt,
            endsAt = entity.endsAt,
            cancelled = entity.cancelled,
        )

    fun toDto(
        entity: MaintenanceWindowEntity,
        targets: List<ProbeEntity>,
        tagIds: List<UUID>,
        occurrences: List<MaintenanceOccurrenceEntity> = emptyList(),
        current: MaintenanceOccurrenceEntity? = null,
        next: MaintenanceOccurrenceEntity? = null,
    ): MaintenanceWindowDto =
        MaintenanceWindowDto(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            startsAt = entity.startsAt,
            durationSeconds = entity.durationSeconds,
            recurrence = entity.recurrence,
            recurrenceUntil = entity.recurrenceUntil,
            timezone = entity.timezone,
            active = entity.active,
            isPublic = entity.isPublic,
            probes = targets.map { ProbeMapper.toProbeListDto(it) }.sortedWith(ProbeNameOrder.by { it.name }),
            probeIds = entity.probes.map { it.id },
            tagIds = tagIds,
            currentOccurrence = current?.let(::toOccurrenceDto),
            nextOccurrence = next?.let(::toOccurrenceDto),
            upcomingOccurrences = occurrences.map(::toOccurrenceDto),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    fun toListDto(
        entity: MaintenanceWindowEntity,
        probeCount: Int,
        tagIds: List<UUID>,
        current: MaintenanceOccurrenceEntity? = null,
        next: MaintenanceOccurrenceEntity? = null,
    ): MaintenanceWindowListDto =
        MaintenanceWindowListDto(
            id = entity.id,
            title = entity.title,
            recurrence = entity.recurrence,
            durationSeconds = entity.durationSeconds,
            timezone = entity.timezone,
            active = entity.active,
            isPublic = entity.isPublic,
            probeCount = probeCount,
            tagIds = tagIds,
            currentOccurrence = current?.let(::toOccurrenceDto),
            nextOccurrence = next?.let(::toOccurrenceDto),
        )
}
