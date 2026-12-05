package fr.tmenier.api.probes.actions

import fr.tmenier.api.probes.requests.BaseSaveProbeRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPushRequest
import fr.tmenier.api.probes.requests.ValidProbeProtocolPushRequest.Companion.PUSH_EVALUATION_INTERVAL_SECONDS
import fr.tmenier.api.probes.services.ProbeLifecycleService
import fr.tmenier.api.probes.services.ResolveProbeContentService
import fr.tmenier.databases.notifications.repositories.NotificationRepository
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.dtos.StoreProbeDto
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.web.BadRequestException
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.UUID

@ApplicationScoped
class SaveProbeAction(
    private val probeRepository: ProbeRepository,
    private val getProbeContentService: ResolveProbeContentService,
    private val notificationRepository: NotificationRepository,
    private val probePushStateRepository: ProbePushStateRepository,
    private val probeLifecycleService: ProbeLifecycleService,
) {
    @Transactional
    fun execute(
        payload: BaseSaveProbeRequest,
        probeId: UUID? = null,
    ): UUID {
        if (payload.notifications.isEmpty() && !notificationRepository.hasDefault()) {
            throw BadRequestException(
                "At least one notification is required: select a channel, or mark one as default.",
            )
        }

        val isUpdate = probeId != null
        val existingProbe =
            probeId?.let {
                ProbeMapper.toDto(probeRepository.findById(it) ?: throw NotFoundException(null))
            }

        val isPush = payload is ValidProbeProtocolPushRequest
        val dto =
            StoreProbeDto(
                id = probeId ?: UUID.randomUUID(),
                name = payload.name,
                interval = if (isPush) PUSH_EVALUATION_INTERVAL_SECONDS else payload.interval!!,
                timeout = if (isPush) PUSH_TIMEOUT_SECONDS else payload.timeout,
                intervalRetry = if (isPush) PUSH_EVALUATION_INTERVAL_SECONDS else payload.intervalRetry!!,
                retry = if (isPush) 0 else payload.retry!!,
                protocol = payload.protocol,
                enabled = payload.enabled == true,
                description = payload.description,
                content = getProbeContentService.resolve(payload, existingProbe),
                alertRepeatSeconds = payload.alertRepeatSeconds,
                logRetentionDays = payload.logRetentionDays,
            )

        if (isUpdate) {
            if (!probeLifecycleService.edit(dto, payload.notifications)) throw NotFoundException(null)
        } else {
            probeRepository.save(dto, payload.notifications)
        }

        syncPushState(dto, existingProbe)

        return dto.id
    }

    private fun syncPushState(
        dto: StoreProbeDto,
        existingProbe: ProbeDTO?,
    ) {
        if (dto.protocol != ProbeProtocol.PUSH) {
            if (existingProbe?.protocol == ProbeProtocol.PUSH) probePushStateRepository.deleteFor(dto.id)
            return
        }

        probePushStateRepository.ensureFor(dto.id)

        val becameActive = existingProbe != null && dto.enabled && !existingProbe.enabled
        val becamePush = existingProbe != null && existingProbe.protocol != ProbeProtocol.PUSH
        if (becameActive || becamePush) probePushStateRepository.rearm(dto.id)
    }

    companion object {
        private const val PUSH_TIMEOUT_SECONDS = 5
    }
}
