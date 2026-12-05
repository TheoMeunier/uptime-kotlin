package fr.tmenier.core.probes.execution

import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.health.HealthCheck
import org.eclipse.microprofile.health.HealthCheckResponse
import org.eclipse.microprofile.health.Readiness

@Readiness
@ApplicationScoped
class ProbeWorkerReadinessCheck(
    private val probeLoopHeartbeat: ProbeLoopHeartbeat,
    private val schedulerStrategy: SchedulerStrategy,
    config: SchedulerConfig,
) : HealthCheck {
    private val region: String = config.worker().name()

    override fun call(): HealthCheckResponse =
        HealthCheckResponse
            .named("probe-worker-scheduler")
            .status(probeLoopHeartbeat.hasTicked())
            .withData("strategy", schedulerStrategy.value)
            .withData("region", region)
            .build()
}
