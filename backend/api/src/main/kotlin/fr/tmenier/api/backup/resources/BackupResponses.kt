package fr.tmenier.api.backup.resources

import fr.tmenier.api.backup.dtos.BackupDocument
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Response
import java.time.LocalDate
import java.time.ZoneOffset

internal fun BackupDocument.asAttachment(): Response {
    val fileName = "uptime-kotlin-backup-${LocalDate.now(ZoneOffset.UTC)}.json"

    return Response
        .ok(this)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
        .header(HttpHeaders.CACHE_CONTROL, "no-store")
        .build()
}
