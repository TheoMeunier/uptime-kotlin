package fr.tmenier.api.statuspages.services

import fr.tmenier.api.probes.services.StatusSnapshotService.Companion.CACHE_MAX_AGE_SECONDS
import fr.tmenier.databases.statuspages.dtos.PublicStatusPageDto
import jakarta.enterprise.context.ApplicationScoped
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@ApplicationScoped
class PublicStatusPageCache {
    private val entries = ConcurrentHashMap<String, Entry>()

    fun getOrCompute(
        slug: String,
        tag: String,
        now: Instant,
        compute: () -> PublicStatusPageDto,
    ): PublicStatusPageDto {
        entries[slug]
            ?.takeIf { it.tag == tag && it.expiresAt.isAfter(now) }
            ?.let { return it.page }

        entries.values.removeIf { !it.expiresAt.isAfter(now) }

        val page = compute()
        entries[slug] = Entry(tag, page, now.plusSeconds(CACHE_MAX_AGE_SECONDS))
        return page
    }

    private data class Entry(
        val tag: String,
        val page: PublicStatusPageDto,
        val expiresAt: Instant,
    )
}
