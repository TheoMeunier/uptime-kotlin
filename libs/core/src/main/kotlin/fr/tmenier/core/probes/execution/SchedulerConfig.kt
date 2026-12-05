package fr.tmenier.core.probes.execution

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault
import java.util.Optional

@ConfigMapping(prefix = "scheduler")
interface SchedulerConfig {
    fun strategy(): Optional<String>

    fun worker(): Worker

    interface Worker {
        @WithDefault("default")
        fun name(): String

        @WithDefault("16")
        fun concurrency(): Int
    }
}
