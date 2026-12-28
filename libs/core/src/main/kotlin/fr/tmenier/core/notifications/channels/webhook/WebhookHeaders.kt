package fr.tmenier.core.notifications.channels.webhook

object WebhookHeaders {
    const val MAX_COUNT = 50
    const val MAX_VALUE_LENGTH = 8_192

    private val NAME = Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")
    private val RESTRICTED = setOf("connection", "content-length", "expect", "host", "upgrade")

    fun isValid(headers: Map<String, String>): Boolean = headers.size <= MAX_COUNT && headers.all { (name, value) -> isValid(name, value) }

    fun isValid(
        name: String,
        value: String,
    ): Boolean =
        NAME.matches(name) &&
            name.lowercase() !in RESTRICTED &&
            value.length <= MAX_VALUE_LENGTH &&
            value.all { it == '\t' || it in ' '..'~' }
}
