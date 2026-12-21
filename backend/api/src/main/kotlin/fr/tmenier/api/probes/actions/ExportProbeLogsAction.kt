package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.entities.ProbeMonitorLogEntity
import fr.tmenier.databases.probes.repositories.ProbeMonitorRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.platform.csv.CsvCell
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ExportProbeLogsAction(
    private val probeRepository: ProbeRepository,
    private val probeMonitorRepository: ProbeMonitorRepository,
) {
    fun execute(probeId: UUID): String {
        if (probeRepository.findByIdOrNull(probeId) == null) {
            throw NotFoundException("Probe not found")
        }

        return buildCsv(probeMonitorRepository.findByProbe(probeId))
    }

    private fun buildCsv(logs: List<ProbeMonitorLogEntity>): String {
        val rows =
            logs.map { log ->
                listOf(
                    log.id.toString(),
                    log.status.name,
                    log.responseTime.toString(),
                    CsvCell.text(log.message),
                    log.runAt.toString(),
                )
            }

        return (listOf(listOf("id", "status", "response_time_ms", "message", "run_at")) + rows)
            .joinToString("\n") { row -> row.joinToString(",") }
    }
}
