package fr.tmenier.api.probes.actions

import fr.tmenier.databases.statuspages.repositories.StatusPageRepository
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class ListPrivateProbeIdsAction(
    private val statusPageRepository: StatusPageRepository,
) {
    fun execute(anonymous: Boolean): Set<UUID> = if (anonymous) statusPageRepository.findPrivateOnlyProbeIds() else emptySet()
}
