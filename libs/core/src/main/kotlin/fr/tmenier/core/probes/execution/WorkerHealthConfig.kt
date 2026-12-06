package fr.tmenier.core.probes.execution

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault
import java.time.Duration

@ConfigMapping(prefix = "worker.health")
interface WorkerHealthConfig {
    @WithDefault("PT1M")
    fun maxTickLag(): Duration
}
