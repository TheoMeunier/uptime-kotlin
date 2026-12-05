package fr.tmenier.api.demo

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.api.maintenances.actions.SaveMaintenanceAction
import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.api.notifications.actions.SaveNotificationAction
import fr.tmenier.api.notifications.requests.BaseSaveNotificationRequest
import fr.tmenier.api.probes.actions.SaveProbeAction
import fr.tmenier.api.probes.requests.BaseSaveProbeRequest
import fr.tmenier.api.statuspages.actions.SaveStatusAnnouncementAction
import fr.tmenier.api.statuspages.actions.SaveStatusPageAction
import fr.tmenier.api.statuspages.requests.SaveStatusAnnouncementRequest
import fr.tmenier.api.statuspages.requests.SaveStatusPageRequest
import fr.tmenier.core.demo.DemoMode
import fr.tmenier.databases.incidents.model.IncidentClosedReason
import fr.tmenier.databases.incidents.repositories.IncidentRepository
import fr.tmenier.databases.probes.repositories.ProbeRepository
import fr.tmenier.databases.users.dtos.UserDto
import fr.tmenier.databases.users.repositories.UserRepository
import fr.tmenier.platform.crypto.BcryptService
import fr.tmenier.platform.logging.logger
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes
import jakarta.validation.Validator
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import fr.tmenier.api.notifications.requests.OnCreate as NotificationOnCreate
import fr.tmenier.api.probes.requests.OnCreate as ProbeOnCreate

@ApplicationScoped
class DemoSeeder(
    private val demoMode: DemoMode,
    private val userRepository: UserRepository,
    private val probeRepository: ProbeRepository,
    private val incidentRepository: IncidentRepository,
    private val bcryptService: BcryptService,
    private val saveNotificationAction: SaveNotificationAction,
    private val saveProbeAction: SaveProbeAction,
    private val saveStatusPageAction: SaveStatusPageAction,
    private val saveMaintenanceAction: SaveMaintenanceAction,
    private val saveStatusAnnouncementAction: SaveStatusAnnouncementAction,
    private val objectMapper: ObjectMapper,
    private val validator: Validator,
) {
    fun onStart(
        @Observes event: StartupEvent,
    ) {
        if (!demoMode.enabled) return

        logger.warn { "Demo mode is ON: the API is read-only and notifications are not delivered." }

        try {
            val seeded = QuarkusTransaction.requiringNew().call { seedIfEmpty() }
            if (seeded) logger.info { "Demo data seeded, sign in with ${demoMode.email}." }
        } catch (e: Exception) {
            logger.error(e) { "Demo seed failed, nothing was written" }
        }
    }

    private fun seedIfEmpty(): Boolean {
        if (userRepository.countAll() > 0) {
            if (userRepository.findByEmailOrNull(demoMode.email) == null) {
                logger.warn { "Demo mode: users exist but none is ${demoMode.email}, the demo credentials will not work." }
            }
            return false
        }

        val seed =
            javaClass.getResourceAsStream(SEED_RESOURCE)?.use { objectMapper.readTree(it) }
                ?: error("Demo seed $SEED_RESOURCE not found")

        userRepository.store(
            UserDto(
                id = UUID.randomUUID(),
                name = seed.path("user_name").asText("Demo"),
                email = demoMode.email,
                password = bcryptService.hashPassword(demoMode.password),
            ),
        )

        saveNotificationAction.execute(
            read(seed.required("notification"), BaseSaveNotificationRequest::class.java, NotificationOnCreate::class.java),
        )

        seed.path("probes").forEach {
            saveProbeAction.execute(read(it, BaseSaveProbeRequest::class.java, ProbeOnCreate::class.java))
        }

        val probeIds = probeRepository.getAll().associate { it.name to it.id }

        val pageIds = mutableMapOf<String, UUID>()
        seed.path("status_pages").forEach { page ->
            val node = page.deepCopy<ObjectNode>()
            node.path("groups").forEach { group ->
                (group as ObjectNode).replaceProbeNames(probeIds)
            }
            pageIds[node.path("slug").asText()] = saveStatusPageAction.execute(read(node, SaveStatusPageRequest::class.java))
        }

        seed.path("maintenances").forEach { maintenance ->
            val node = maintenance.deepCopy<ObjectNode>()
            val startsInHours = node.remove("starts_in_hours")?.asLong() ?: DEFAULT_STARTS_IN_HOURS
            node.put(
                "starts_at",
                Instant
                    .now()
                    .plus(Duration.ofHours(startsInHours))
                    .truncatedTo(ChronoUnit.HOURS)
                    .toString(),
            )
            node.replaceProbeNames(probeIds)
            saveMaintenanceAction.execute(read(node, SaveMaintenanceRequest::class.java))
        }

        seedIncidents(seed.path("incidents"), probeIds)
        seedAnnouncements(seed.path("announcements"), pageIds)

        return true
    }

    /** Past outages, so that the incidents page shows what the tool records from the first visit. */
    private fun seedIncidents(
        incidents: JsonNode,
        probeIds: Map<String, UUID>,
    ) {
        val now = Instant.now().truncatedTo(ChronoUnit.SECONDS)

        incidents.forEach { node ->
            val name = node.required("probe").asText()
            val probeId = probeIds[name] ?: error("Demo seed: unknown probe '$name'")
            val probe = probeRepository.findById(probeId) ?: error("Demo seed: probe '$name' was not created")
            val startedAt = now.minus(Duration.ofHours(node.required("started_hours_ago").asLong()))
            val endedAt = startedAt.plusSeconds(node.required("duration_seconds").asLong())

            val incident =
                incidentRepository.open(
                    probe = probe,
                    startedAt = startedAt,
                    confirmedAt = minOf(startedAt.plusSeconds(probe.interval.toLong()), endedAt),
                    message = node.path("message").asText(""),
                    checkTaskId = null,
                )
            node.path("acknowledged_after_seconds").takeIf { it.isNumber }?.let {
                incident.acknowledgedAt = minOf(incident.confirmedAt.plusSeconds(it.asLong()), endedAt)
            }
            node.path("note").takeIf { it.isTextual }?.let {
                incident.note = it.asText()
                incident.noteUpdatedAt = minOf(endedAt.plusSeconds(NOTE_WRITTEN_AFTER_SECONDS), now)
            }
            incidentRepository.close(probe.id, endedAt, IncidentClosedReason.RECOVERY)
        }
    }

    /** One announcement shown now and a few past ones, so that the public pages show their history. */
    private fun seedAnnouncements(
        announcements: JsonNode,
        pageIds: Map<String, UUID>,
    ) {
        val now = Instant.now().truncatedTo(ChronoUnit.MINUTES)

        announcements.forEach { announcement ->
            val node = announcement.deepCopy<ObjectNode>()
            val startedHoursAgo = node.remove("starts_hours_ago")?.asLong() ?: 0L
            node.put("starts_at", now.minus(Duration.ofHours(startedHoursAgo)).toString())
            node.remove("ends_hours_ago")?.let { node.put("ends_at", now.minus(Duration.ofHours(it.asLong())).toString()) }

            val slugs = node.remove("status_pages")?.map { it.asText() }.orEmpty()
            val ids = slugs.map { pageIds[it] ?: error("Demo seed: unknown status page '$it'") }
            node.set<JsonNode>("status_page_ids", objectMapper.valueToTree(ids))

            saveStatusAnnouncementAction.execute(read(node, SaveStatusAnnouncementRequest::class.java))
        }
    }

    private fun ObjectNode.replaceProbeNames(probeIds: Map<String, UUID>) {
        val names = remove("probes") ?: return
        val ids = names.map { probeIds[it.asText()] ?: error("Demo seed: unknown probe '${it.asText()}'") }
        set<JsonNode>("probe_ids", objectMapper.valueToTree(ids))
    }

    private fun <T : Any> read(
        node: JsonNode,
        type: Class<T>,
        vararg groups: Class<*>,
    ): T {
        val value = objectMapper.treeToValue(node, type)
        val violations = validator.validate(value, *groups)
        require(violations.isEmpty()) {
            "Demo seed: invalid ${value::class.simpleName}: " +
                violations.joinToString { "${it.propertyPath} ${it.message}" }
        }
        return value
    }

    companion object {
        private const val SEED_RESOURCE = "/demo/seed.json"
        private const val DEFAULT_STARTS_IN_HOURS = 24L
        private const val NOTE_WRITTEN_AFTER_SECONDS = 900L
    }
}
