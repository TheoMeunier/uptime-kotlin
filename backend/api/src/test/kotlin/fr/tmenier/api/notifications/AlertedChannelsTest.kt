package fr.tmenier.api.notifications

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.incidents.IncidentFixtures
import fr.tmenier.api.maintenances.actions.SaveMaintenanceAction
import fr.tmenier.api.maintenances.requests.SaveMaintenanceRequest
import fr.tmenier.api.notifications.actions.DeleteNotificationAction
import fr.tmenier.api.tags.actions.SaveTagAction
import fr.tmenier.api.tags.requests.SaveTagRequest
import fr.tmenier.core.probes.service.ProbeResultService
import fr.tmenier.databases.maintenances.repositories.MaintenanceWindowRepository
import fr.tmenier.databases.notifications.model.NotificationEvent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.databases.tags.repositories.TagRepository
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/** From the result of a check to the messages waiting to be sent: who is told, how many times. */
@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class AlertedChannelsTest {
    @Inject
    lateinit var probeFixtures: IncidentFixtures

    @Inject
    lateinit var channelFixtures: DeliveryFixtures

    @Inject
    lateinit var probeResultService: ProbeResultService

    @Inject
    lateinit var saveTag: SaveTagAction

    @Inject
    lateinit var saveMaintenance: SaveMaintenanceAction

    @Inject
    lateinit var deleteNotification: DeleteNotificationAction

    @Inject
    lateinit var tagRepository: TagRepository

    @Inject
    lateinit var windowRepository: MaintenanceWindowRepository

    @Inject
    lateinit var em: EntityManager

    private val probes = mutableListOf<UUID>()
    private val channels = mutableListOf<UUID>()
    private val tags = mutableListOf<UUID>()
    private val windows = mutableListOf<UUID>()
    private val t0 = Instant.now().truncatedTo(ChronoUnit.SECONDS)

    @AfterEach
    fun cleanUp() {
        inTransaction { windows.forEach { windowRepository.delete(it) } }
        probes.forEach(channelFixtures::deleteDeliveries)
        inTransaction {
            probes.forEach {
                em.createNativeQuery("DELETE FROM probes_notifications_channels WHERE probe_id = :id").setParameter("id", it).executeUpdate()
            }
        }
        channels.forEach(channelFixtures::deleteChannel)
        probes.forEach(probeFixtures::delete)
        inTransaction { tags.forEach { tagRepository.delete(it) } }
    }

    @Test
    fun `without any tag, the channels linked to the probe are alerted as before`() {
        val probe = probe()
        val linked = listOf(channel(), channel()).onEach { link(probe, it) }
        channel()

        fail(probe, at = t0)

        assertEquals(linked.associateWith { listOf(NotificationEvent.FAILURE) }, messages(probe))
    }

    @Test
    fun `a probe with neither channel nor tag alerts nobody`() {
        val probe = probe()
        val tagged = channel()
        target(tagged, listOf(tag(listOf(probe()))))

        fail(probe, at = t0)

        assertEquals(emptyMap<UUID, List<NotificationEvent>>(), messages(probe))
    }

    @Test
    fun `a channel reached directly and through two tags gets each message once, from the failure to the recovery`() {
        val probe = probe()
        val direct = channel().also { link(probe, it) }
        val byTag = channel()
        val everyWay = channel().also { link(probe, it) }
        val prod = tag(listOf(probe))
        val database = tag(listOf(probe))
        target(byTag, listOf(prod))
        target(everyWay, listOf(prod, database))
        repeatAlertsEveryMinute(probe)

        fail(probe, at = t0)
        fail(probe, at = t0.plusSeconds(30))
        fail(probe, at = t0.plusSeconds(90))
        check(probe, ProbeMonitorLogStatus.SUCCESS, at = t0.plusSeconds(120))

        val expected = listOf(NotificationEvent.FAILURE, NotificationEvent.REMINDER, NotificationEvent.RECOVERY).sorted()
        assertEquals(setOf(direct, byTag, everyWay).associateWith { expected }, messages(probe))
    }

    @Test
    fun `a window that targets a tag mutes its probes only`() {
        val muted = probe()
        val other = probe()
        val channel = channel()
        link(muted, channel)
        link(other, channel)
        val tag = tag(listOf(muted))
        windows +=
            saveMaintenance.execute(
                SaveMaintenanceRequest().apply {
                    title = "it-alerted-channels"
                    startsAt = t0.minusSeconds(60)
                    durationSeconds = 3_600
                    tagIds = listOf(tag)
                },
            )

        fail(muted, at = t0)
        fail(other, at = t0)

        assertEquals(emptyMap<UUID, List<NotificationEvent>>(), messages(muted))
        assertEquals(mapOf(channel to listOf(NotificationEvent.FAILURE)), messages(other))
    }

    @Test
    fun `a channel that targets a tag can be deleted, and the others are still alerted`() {
        val probe = probe()
        val tag = tag(listOf(probe))
        val removed = channel()
        val kept = channel()
        target(removed, listOf(tag))
        target(kept, listOf(tag))

        deleteNotification.execute(removed)
        fail(probe, at = t0)

        assertEquals(mapOf(kept to listOf(NotificationEvent.FAILURE)), messages(probe))
    }

    private fun probe(): UUID = probeFixtures.probe().also(probes::add)

    private fun channel(): UUID = channelFixtures.channel().also(channels::add)

    private fun tag(probeIds: List<UUID>): UUID =
        saveTag
            .execute(
                SaveTagRequest().apply {
                    name = "it-alerted-${UUID.randomUUID()}"
                    this.probeIds = probeIds
                },
            ).also(tags::add)

    private fun target(
        channel: UUID,
        tagIds: List<UUID>,
    ) = inTransaction { tagRepository.assignToNotification(channel, tagIds) }

    private fun link(
        probe: UUID,
        channel: UUID,
    ) {
        inTransaction {
            em
                .createNativeQuery("INSERT INTO probes_notifications_channels (probe_id, notification_channel_id) VALUES (:probe, :channel)")
                .setParameter("probe", probe)
                .setParameter("channel", channel)
                .executeUpdate()
        }
    }

    private fun repeatAlertsEveryMinute(probe: UUID) {
        inTransaction {
            em.createNativeQuery("UPDATE probes SET alert_repeat_seconds = 60 WHERE id = :id").setParameter("id", probe).executeUpdate()
        }
    }

    private fun fail(
        probe: UUID,
        at: Instant,
    ) = check(probe, ProbeMonitorLogStatus.FAILURE, at)

    private fun check(
        probe: UUID,
        status: ProbeMonitorLogStatus,
        at: Instant,
    ) {
        probeResultService.saveProbeMonitorLog(
            probeId = probe,
            runAt = at,
            result = ProbeResult(status = status, responseTime = 1, message = status.name, runAt = at),
        )
    }

    private fun messages(probe: UUID): Map<UUID, List<NotificationEvent>> =
        inTransaction {
            em
                .createNativeQuery("SELECT notification_channel_id, event FROM notification_deliveries WHERE probe_id = :id")
                .setParameter("id", probe)
                .resultList
                .map { it as Array<*> }
                .groupBy({ it[0] as UUID }, { NotificationEvent.entries[(it[1] as Number).toInt()] })
                .mapValues { (_, events) -> events.sorted() }
        }

    private fun <T> inTransaction(block: () -> T): T = QuarkusTransaction.requiringNew().call { block() }
}
