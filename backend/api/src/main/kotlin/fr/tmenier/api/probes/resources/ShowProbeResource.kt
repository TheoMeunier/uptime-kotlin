package fr.tmenier.api.probes.resources

import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.maintenances.repositories.MaintenanceOccurrenceRepository
import fr.tmenier.databases.probes.dtos.ProbeUptimeDTO
import fr.tmenier.databases.probes.mappers.ProbeMapper
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.repositories.ProbeLogRollupRepository
import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.model.UserRole
import fr.tmenier.platform.logging.logger
import io.quarkus.security.identity.SecurityIdentity
import jakarta.annotation.security.RolesAllowed
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Path("/api/probes/{probeId}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class ShowProbeResource(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
    private val maintenanceOccurrenceRepository: MaintenanceOccurrenceRepository,
    private val incidentRepository: IncidentRepository,
    private val rollupRepository: ProbeLogRollupRepository,
    private val probePushStateRepository: ProbePushStateRepository,
    private val identity: SecurityIdentity,
    private val clock: Clock,
) {
    @GET
    @RolesAllowed(UserRole.ADMIN_ROLE, UserRole.VIEWER_ROLE)
    fun show(
        @PathParam("probeId") probeId: UUID,
        @QueryParam("hours") hours: Long,
    ): Response {
        val probeEntity =
            probeRepository.findByIdOrNull(probeId)
                ?: run {
                    logger.warn { "Probe details requested for unknown probe $probeId" }
                    throw NotFoundException("Probe not found")
                }

        val validHours = setOf(1L, 3L, 6L, 24L, 168L)
        if (hours !in validHours) {
            throw BadRequestException("hours must be one of: 1, 3, 6, 24, 168")
        }

        val now = clock.instant()
        val from = now.minus(hours, ChronoUnit.HOURS)
        val monitors =
            probeMonitorRepository.findByProbeAfter(
                probeId = probeId,
                after = from,
            )
        val uptimes = computeUptimes(probeId)

        val maintenance =
            maintenanceOccurrenceRepository
                .findMaintenanceStateByProbe(
                    at = now,
                    horizon = now.plus(Duration.ofDays(MAINTENANCE_LOOKAHEAD_DAYS)),
                )[probeId]
        val maintenancePeriods =
            maintenanceOccurrenceRepository.findByProbeBetween(
                probeId = probeId,
                from = from,
                to = now,
            )
        val incidentPeriods = incidentRepository.findPeriods(probeId = probeId, from = from, to = now)

        return Response
            .ok(
                ProbeMapper.toShowDto(
                    entity = probeEntity,
                    monitors = monitors,
                    uptimes = uptimes,
                    maintenance = maintenance,
                    maintenancePeriods = maintenancePeriods,
                    incidentPeriods = incidentPeriods,
                    push =
                        probePushStateRepository
                            .takeIf { probeEntity.protocol == ProbeProtocol.PUSH }
                            ?.findByProbeId(probeId),
                    revealPushToken = identity.hasRole(UserRole.ADMIN_ROLE),
                ),
            ).build()
    }

    private fun computeUptimes(probeId: UUID): ProbeUptimeDTO {
        val now = clock.instant()
        val watermark = rollupRepository.watermark()
        return ProbeUptimeDTO(
            h24 = computeUptime(probeId, now.minus(24, ChronoUnit.HOURS), now, watermark),
            d7 = computeUptime(probeId, now.minus(7, ChronoUnit.DAYS), now, watermark),
            d30 = computeUptime(probeId, now.minus(30, ChronoUnit.DAYS), now, watermark),
        )
    }

    private fun computeUptime(
        probeId: UUID,
        from: Instant,
        to: Instant,
        watermark: Instant?,
    ): Double =
        rollupRepository
            .uptimeCounts(listOf(probeId), from, to, watermark)[probeId]
            ?.percent ?: 100.0

    companion object {
        private const val MAINTENANCE_LOOKAHEAD_DAYS = 30L
    }
}
