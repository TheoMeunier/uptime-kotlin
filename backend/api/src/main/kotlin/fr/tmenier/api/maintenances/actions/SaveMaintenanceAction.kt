package fr.tmenier.api.maintenances.actions

import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.core.maintenances.service.MaintenanceConfig
import fr.tmenier.core.maintenances.service.MaintenanceMaterialiser
import fr.tmenier.databases.maintenances.dtos.SaveMaintenanceWindowDto
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.databases.tags.repositories.TagRepository
import fr.tmenier.platform.web.BadRequestException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock
import java.time.ZoneId
import java.util.UUID

@ApplicationScoped
class SaveMaintenanceAction(
    private val maintenanceWindowRepository: MaintenanceWindowRepository,
    private val maintenanceMaterialiser: MaintenanceMaterialiser,
    private val tagRepository: TagRepository,
    private val clock: Clock,
    config: MaintenanceConfig,
) {
    private val maxDurationHours: Int = config.maxDurationHours()

    @Transactional
    fun execute(
        payload: SaveMaintenanceRequest,
        maintenanceId: UUID? = null,
    ): UUID {
        validate(payload)

        val isUpdate = maintenanceId != null
        val dto =
            SaveMaintenanceWindowDto(
                id = maintenanceId ?: UUID.randomUUID(),
                title = payload.title.trim(),
                description = payload.description?.trim()?.ifEmpty { null },
                startsAt = payload.startsAt,
                durationSeconds = payload.durationSeconds,
                recurrence = payload.recurrence,
                recurrenceUntil = payload.recurrenceUntil,
                timezone = payload.timezone,
                active = payload.active,
                isPublic = payload.isPublic,
            )

        if (isUpdate) {
            maintenanceWindowRepository.update(dto, payload.probeIds)
            maintenanceMaterialiser.rebuildFuture(dto.id, clock.instant())
        } else {
            maintenanceWindowRepository.save(dto, payload.probeIds)
            maintenanceMaterialiser.materialiseWindow(dto.id, clock.instant())
        }
        payload.tagIds?.let { tagRepository.assignToMaintenance(dto.id, it) }

        return dto.id
    }

    fun validate(payload: SaveMaintenanceRequest) {
        runCatching { ZoneId.of(payload.timezone) }
            .onFailure { throw BadRequestException("Unknown timezone: ${payload.timezone}") }

        val maxDurationSeconds = maxDurationHours * SECONDS_PER_HOUR
        if (payload.durationSeconds > maxDurationSeconds) {
            throw BadRequestException(
                "Duration must be at most $maxDurationHours hours. " +
                    "A maintenance window nobody remembers to close is a monitoring system silently disarmed.",
            )
        }

        payload.recurrenceUntil?.let {
            if (!it.isAfter(payload.startsAt)) {
                throw BadRequestException("Recurrence end must be after the first occurrence")
            }
        }
    }

    companion object {
        private const val SECONDS_PER_HOUR = 3_600
    }
}
