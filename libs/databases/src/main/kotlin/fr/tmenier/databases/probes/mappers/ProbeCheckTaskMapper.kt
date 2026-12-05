package fr.tmenier.databases.probes.mappers

import fr.tmenier.databases.probes.dtos.ProbeCheckTaskDto
import fr.tmenier.databases.probes.entities.ProbeCheckTaskEntity

object ProbeCheckTaskMapper {
    fun toDto(entity: ProbeCheckTaskEntity): ProbeCheckTaskDto =
        ProbeCheckTaskDto(
            id = entity.id,
            probeId = entity.probeId,
            region = entity.region,
            attemptNumber = entity.attemptNumber,
            status = entity.status,
            scheduledAt = entity.scheduledAt,
            availableAt = entity.availableAt,
            claimedBy = entity.claimedBy,
            leaseUntil = entity.leaseUntil,
            deliveryAttempts = entity.deliveryAttempts,
            maxDeliveryAttempts = entity.maxDeliveryAttempts,
            previousFailedAt = entity.previousFailedAt,
            resultMessage = entity.resultMessage,
            createdAt = entity.createdAt,
        )
}
