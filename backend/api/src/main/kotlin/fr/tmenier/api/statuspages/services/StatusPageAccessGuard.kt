package fr.tmenier.api.statuspages.services

import fr.tmenier.api.probes.services.StatusSnapshotService.Companion.CACHE_POLICY
import fr.tmenier.api.probes.services.StatusSnapshotService.Companion.PRIVATE_CACHE_POLICY
import fr.tmenier.databases.settings.repositories.InstanceSettingsRepository
import fr.tmenier.databases.statuspages.repositories.StatusPageRepository
import fr.tmenier.platform.web.NotFoundException
import io.quarkus.security.identity.SecurityIdentity
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

@ApplicationScoped
class StatusPageAccessGuard(
    private val statusPageRepository: StatusPageRepository,
    private val instanceSettingsRepository: InstanceSettingsRepository,
    private val identity: SecurityIdentity,
) {
    @Transactional
    fun ensureReadable(slug: String): String {
        val isPrivate = statusPageRepository.isPrivateBySlug(slug)

        if (isPrivate == null || (isPrivate && identity.isAnonymous)) {
            throw NotFoundException("Status page not found: $slug")
        }

        return if (isPrivate) PRIVATE_CACHE_POLICY else CACHE_POLICY
    }

    @Transactional
    fun ensureGlobalReadable() {
        if (identity.isAnonymous && instanceSettingsRepository.isDefaultStatusPagePrivate()) {
            throw NotFoundException("Status page not found")
        }
    }
}
