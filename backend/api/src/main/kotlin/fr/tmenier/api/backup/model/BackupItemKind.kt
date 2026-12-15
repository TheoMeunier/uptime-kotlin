package fr.tmenier.api.backup.model

enum class BackupItemKind(
    val keyField: String,
    private val copySuffix: String,
    val reusedOnConflict: Boolean = false,
) {
    TAG("name", " (%d)", reusedOnConflict = true),
    NOTIFICATION("name", " (%d)"),
    PROBE("name", " (%d)"),
    MAINTENANCE("title", " (%d)"),
    STATUS_PAGE("slug", "-%d"),
    ANNOUNCEMENT("title", " (%d)"),
    ;

    fun copyKey(
        key: String,
        number: Int,
    ): String = key + copySuffix.format(number)
}
