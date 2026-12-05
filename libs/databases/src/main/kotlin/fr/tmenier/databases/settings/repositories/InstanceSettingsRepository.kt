package fr.tmenier.databases.settings.repositories

import fr.tmenier.databases.settings.entities.InstanceSettingsEntity
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class InstanceSettingsRepository : PanacheRepositoryBase<InstanceSettingsEntity, Short> {
    fun get(): InstanceSettingsEntity =
        findById(InstanceSettingsEntity.SINGLETON_ID)
            ?: InstanceSettingsEntity().also { it.persist() }

    fun defaultLogRetentionDays(): Int? = findById(InstanceSettingsEntity.SINGLETON_ID)?.logRetentionDays

    fun updateLogRetentionDays(days: Int?): InstanceSettingsEntity {
        val settings = get()
        settings.logRetentionDays = days
        return settings
    }

    fun isDefaultStatusPagePrivate(): Boolean = findById(InstanceSettingsEntity.SINGLETON_ID)?.defaultStatusPagePrivate ?: false

    fun updateDefaultStatusPagePrivate(isPrivate: Boolean): InstanceSettingsEntity {
        val settings = get()
        settings.defaultStatusPagePrivate = isPrivate
        return settings
    }
}
