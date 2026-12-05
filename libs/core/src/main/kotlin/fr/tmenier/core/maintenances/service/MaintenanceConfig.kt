package fr.tmenier.core.maintenances.service

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault

@ConfigMapping(prefix = "maintenance")
interface MaintenanceConfig {
    @WithDefault("90")
    fun horizonDays(): Int

    @WithDefault("24")
    fun maxDurationHours(): Int
}
