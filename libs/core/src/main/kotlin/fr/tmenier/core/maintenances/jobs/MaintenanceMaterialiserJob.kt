package fr.tmenier.core.maintenances.jobs

import fr.tmenier.core.maintenances.service.MaintenanceMaterialiser
import fr.tmenier.databases.locks.repositories.AdvisoryLockRepository
import fr.tmenier.platform.logging.logger
import io.quarkus.scheduler.Scheduled
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.time.Clock

@ApplicationScoped
class MaintenanceMaterialiserJob(
    private val maintenanceMaterialiser: MaintenanceMaterialiser,
    private val advisoryLockRepository: AdvisoryLockRepository,
    private val clock: Clock,
) {
    @Scheduled(cron = "0 10 * * * ?", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    @Transactional
    fun materialise() {
        if (!advisoryLockRepository.tryLock(AdvisoryLockRepository.MAINTENANCE_MATERIALISER)) {
            logger.debug { "Maintenance materialisation skipped: another worker holds the lock" }
            return
        }

        try {
            val inserted = maintenanceMaterialiser.materialiseAll(clock.instant())
            if (inserted > 0) {
                logger.info { "Materialised $inserted maintenance occurrence(s)" }
            }
        } catch (error: Exception) {
            logger.error(error) { "Failed to materialise maintenance occurrences" }
        }
    }
}
