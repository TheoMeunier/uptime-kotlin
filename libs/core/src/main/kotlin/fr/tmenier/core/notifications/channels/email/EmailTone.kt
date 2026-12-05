package fr.tmenier.core.notifications.channels.email

internal enum class EmailTone(
    val accent: String,
    val soft: String,
) {
    DOWN("#DC2626", "#FEF2F2"),
    DEGRADED("#D97706", "#FFFBEB"),
    STILL_DOWN("#EA580C", "#FFF7ED"),
    UP("#16A34A", "#F0FDF4"),
    TEST("#2563EB", "#EFF6FF"),
}
