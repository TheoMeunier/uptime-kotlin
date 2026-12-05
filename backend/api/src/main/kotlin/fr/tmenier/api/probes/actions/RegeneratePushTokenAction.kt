package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.NotFoundException
import java.util.UUID

@ApplicationScoped
class RegeneratePushTokenAction(
    private val probePushStateRepository: ProbePushStateRepository,
) {
    fun execute(probeId: UUID): String =
        probePushStateRepository.regenerateToken(probeId)
            ?: throw NotFoundException("Push monitor not found")
}
