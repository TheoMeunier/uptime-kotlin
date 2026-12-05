package fr.tmenier.api.incidents.services

import fr.tmenier.api.incidents.dtos.IncidentExport
import fr.tmenier.api.incidents.dtos.IncidentExportRow
import fr.tmenier.databases.incidents.model.IncidentState
import fr.tmenier.platform.csv.CsvCell
import fr.tmenier.platform.time.toHumanReadable
import java.time.Duration
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object IncidentCsvWriter {
    private const val BYTE_ORDER_MARK = "﻿"
    private const val LINE_END = "\r\n"

    private val HEADER =
        listOf(
            "incident_id",
            "probe_id",
            "probe_name",
            "state",
            "started_at",
            "confirmed_at",
            "ended_at",
            "duration_seconds",
            "duration",
            "downtime_in_period_seconds",
            "closed_reason",
            "acknowledged_at",
            "opening_message",
            "note",
        )

    fun write(export: IncidentExport): String {
        val lines = listOf(HEADER.joinToString(",")) + export.rows.map { line(it, export.zone) }

        return lines.joinToString(LINE_END, prefix = BYTE_ORDER_MARK, postfix = LINE_END)
    }

    fun fileName(export: IncidentExport): String {
        val firstDay = export.from.atZone(export.zone).toLocalDate()
        val month = YearMonth.from(firstDay)
        val next = month.plusMonths(1)

        fun startOf(yearMonth: YearMonth): Instant = yearMonth.atDay(1).atStartOfDay(export.zone).toInstant()

        if (export.from == startOf(month) && export.to == startOf(next)) return "incidents-$month.csv"

        return "incidents-${firstDay}_${export.to.atZone(export.zone).toLocalDate()}.csv"
    }

    private fun line(
        row: IncidentExportRow,
        zone: ZoneId,
    ): String {
        val incident = row.incident
        val state = if (incident.endedAt == null) IncidentState.OPEN else IncidentState.CLOSED

        return listOf(
            incident.id.toString(),
            incident.probeId.toString(),
            text(incident.probeName),
            state.name.lowercase(),
            date(incident.startedAt, zone),
            date(incident.confirmedAt, zone),
            date(incident.endedAt, zone),
            incident.durationSeconds?.toString().orEmpty(),
            incident.durationSeconds?.let { Duration.ofSeconds(it).toHumanReadable() }.orEmpty(),
            row.downtimeInPeriodSeconds.toString(),
            incident.closedReason?.name.orEmpty(),
            date(incident.acknowledgedAt, zone),
            text(incident.openingMessage),
            text(incident.note),
        ).joinToString(",")
    }

    private fun date(
        value: Instant?,
        zone: ZoneId,
    ): String =
        value
            ?.truncatedTo(ChronoUnit.SECONDS)
            ?.atZone(zone)
            ?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            .orEmpty()

    private fun text(value: String?): String = CsvCell.text(value)
}
