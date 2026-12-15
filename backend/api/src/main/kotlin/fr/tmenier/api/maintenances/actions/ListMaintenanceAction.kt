package fr.tmenier.api.maintenances.actions

import fr.tmenier.databases.maintenances.dtos.MaintenanceWindowDto
import fr.tmenier.databases.maintenances.dtos.MaintenanceWindowListDto
import fr.tmenier.databases.maintenances.entities.MaintenanceWindowEntity
import fr.tmenier.databases.maintenances.mappers.MaintenanceMapper
import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock
import java.time.Instant
import java.util.UUID

@ApplicationScoped
class ListMaintenanceAction(
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
    private val tagRepository: TagRepository,
    private val clock: Clock,
) {
    @Transactional
    fun execute(): List<MaintenanceWindowListDto> {
        val now = clock.instant()
        val windows = maintenanceWindowRepository.getAll()
        return toListDtos(windows, now)
    }

    @Transactional
    fun show(maintenanceId: UUID): MaintenanceWindowDto {
        val now = clock.instant()
        val window =
            maintenanceWindowRepository.findByIdOrNull(maintenanceId)
                ?: throw NotFoundException("Maintenance window not found: $maintenanceId")

        return MaintenanceMapper.toDto(
            entity = window,
            targets = maintenanceWindowRepository.findTargets(maintenanceId),
            tagIds = tagRepository.tagIdsByMaintenance()[maintenanceId].orEmpty(),
            occurrences = maintenanceOccurrenceRepository.findUpcoming(maintenanceId, now),
            current = maintenanceOccurrenceRepository.findCurrent(maintenanceId, now),
            next = maintenanceOccurrenceRepository.findNext(maintenanceId, now),
        )
    }

    @Transactional
    fun byProbe(probeId: UUID): List<MaintenanceWindowListDto> {
        val now = clock.instant()
        val windows = maintenanceWindowRepository.findByProbe(probeId)
        return toListDtos(windows, now)
    }

    private fun toListDtos(
        windows: List<MaintenanceWindowEntity>,
        now: Instant,
    ): List<MaintenanceWindowListDto> {
        if (windows.isEmpty()) return emptyList()

        val occurrences = maintenanceOccurrenceRepository.findCurrentAndNextByWindows(windows.map { it.id }, now)
        val probeCounts = maintenanceWindowRepository.countTargets()
        val tagIds = tagRepository.tagIdsByMaintenance()

        return windows.map { window ->
            val (current, next) = occurrences[window.id] ?: (null to null)
            MaintenanceMapper.toListDto(
                entity = window,
                probeCount = probeCounts[window.id] ?: 0,
                tagIds = tagIds[window.id].orEmpty(),
                current = current,
                next = next,
            )
        }
    }
}
