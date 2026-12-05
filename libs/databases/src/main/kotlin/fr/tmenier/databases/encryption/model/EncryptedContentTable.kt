package fr.tmenier.databases.encryption.model

enum class EncryptedContentTable(
    val tableName: String,
) {
    PROBES("probes"),
    NOTIFICATION_CHANNELS("notifications_channels"),
}
