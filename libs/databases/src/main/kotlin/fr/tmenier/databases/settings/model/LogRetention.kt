package fr.tmenier.databases.settings.model

object LogRetention {
    const val MIN_DAYS: Int = 7
    const val MAX_DAYS: Int = 3650
    const val KEEP_FOREVER: Int = 0

    fun isValidDefault(days: Int?): Boolean = days == null || days in MIN_DAYS..MAX_DAYS

    fun isValidOverride(days: Int?): Boolean = days == null || days == KEEP_FOREVER || days in MIN_DAYS..MAX_DAYS

    fun effective(
        probeDays: Int?,
        defaultDays: Int?,
    ): Int? {
        val days = probeDays ?: defaultDays
        return days?.takeIf { it != KEEP_FOREVER }
    }
}
