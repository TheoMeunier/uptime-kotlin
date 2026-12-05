package fr.tmenier.platform.config

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault

@ConfigMapping(prefix = "uptime")
interface UptimeConfig {
    @WithDefault("dev")
    fun version(): String
}
