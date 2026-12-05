package fr.tmenier.api.incidents.dtos

import fr.tmenier.databases.incidents.dtos.IncidentDto
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.Instant
import java.time.ZoneId

@RegisterForReflection
data class IncidentExport(
    val from: Instant,
    val to: Instant,
    val zone: ZoneId,
    val generatedAt: Instant,
    val rows: List<IncidentExportRow>,
)

@RegisterForReflection
data class IncidentExportRow(
    val incident: IncidentDto,
    val downtimeInPeriodSeconds: Long,
)
