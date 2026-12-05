package fr.tmenier.core.notifications.channels.webpush

import fr.tmenier.databases.notifications.repositories.WebPushSubscriptionRepository
import fr.tmenier.platform.logging.logger
import jakarta.enterprise.context.ApplicationScoped

fun interface ExpiredSubscriptions {
    fun forget(endpoint: String)
}

@ApplicationScoped
class StoredExpiredSubscriptions(
    private val repository: WebPushSubscriptionRepository,
) : ExpiredSubscriptions {
    override fun forget(endpoint: String) {
        runCatching { repository.removeEndpoint(endpoint) }
            .onSuccess { if (it > 0) logger.info { "Removed an expired browser subscription from $it Web Push channel(s)" } }
            .onFailure { logger.warn { "Could not remove an expired browser subscription: ${it.message}" } }
    }
}
