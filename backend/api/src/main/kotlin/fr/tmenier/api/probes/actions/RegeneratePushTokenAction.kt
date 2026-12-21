package fr.tmenier.api.probes.actions

import fr.tmenier.databases.probes.repositories.ProbePushStateRepository
import fr.tmenier.platform.web.NotFoundException
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class RegeneratePushTokenAction(
    private val probePushStateRepository: ProbePushStateRepository,
) {
    fun execute(probeId: UUID): String =
        probePushStateRepository.regenerateToken(probeId)
            ?: throw NotFoundException("Push monitor not found")
}
