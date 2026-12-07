package fr.tmenier.api.probes

import fr.tmenier.api.deployments.ApiOnlyProfile
import fr.tmenier.api.incidents.IncidentFixtures
import fr.tmenier.api.notifications.DeliveryFixtures
import fr.tmenier.databases.probes.repositories.ProbeRepository
import io.quarkus.narayana.jta.QuarkusTransaction
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import jakarta.inject.Inject
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@TestProfile(ApiOnlyProfile::class)
class ProbeNotificationsFetchTest {
    @Inject
    lateinit var incidentFixtures: IncidentFixtures

    @Inject
    lateinit var deliveryFixtures: DeliveryFixtures

    @Inject
    lateinit var probeRepository: ProbeRepository

    @Inject
    lateinit var em: EntityManager

    private val probes = mutableListOf<UUID>()
    private val channels = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        QuarkusTransaction.requiringNew().run {
            probes.forEach {
                em.createNativeQuery("DELETE FROM probes_notifications_channels WHERE probe_id = :id").setParameter("id", it).executeUpdate()
            }
        }
        probes.forEach(incidentFixtures::delete)
        channels.forEach(deliveryFixtures::deleteChannel)
    }

    @Test
    fun `the edit query loads every notification channel of the probe`() {
        val probe = incidentFixtures.probe().also(probes::add)
        val linked = List(3) { deliveryFixtures.channel().also(channels::add) }
        QuarkusTransaction.requiringNew().run {
            linked.forEach { channel ->
                em
                    .createNativeQuery("INSERT INTO probes_notifications_channels (probe_id, notification_channel_id) VALUES (:probe, :channel)")
                    .setParameter("probe", probe)
                    .setParameter("channel", channel)
                    .executeUpdate()
            }
        }

        val loaded =
            QuarkusTransaction.requiringNew().call {
                probeRepository
                    .findByIdWithNotificationsOrNull(probe)!!
                    .notifications
                    .map { it.id }
                    .toSet()
            }

        assertEquals(linked.toSet(), loaded)
    }
}
