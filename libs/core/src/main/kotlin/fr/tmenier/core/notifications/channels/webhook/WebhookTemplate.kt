package fr.tmenier.core.notifications.channels.webhook

import fr.tmenier.core.notifications.service.JsonText
import java.net.URLEncoder
import java.text.Normalizer

object WebhookTemplate {
    enum class Escaping { NONE, JSON, URL, HEADER }

    private val VARIABLE = Regex("""\{\{\s*([A-Za-z]+)\s*}}""")
    private val SECTION = Regex("""\{\{#(problem|recovery)}}(.*?)\{\{/\1}}""", RegexOption.DOT_MATCHES_ALL)
    private val DIACRITICS = Regex("""\p{M}+""")
    private val NOT_HEADER_TEXT = Regex("[^ -~]")

    fun render(
        template: String,
        variables: Map<String, String>,
        recovery: Boolean,
        escaping: Escaping,
    ): String {
        val kept =
            SECTION.replace(template) { match ->
                if ((match.groupValues[1] == "recovery") == recovery) match.groupValues[2] else ""
            }
        return VARIABLE.replace(kept) { match ->
            variables[match.groupValues[1]]?.let { escape(it, escaping) } ?: match.value
        }
    }

    fun bodyEscaping(contentType: String): Escaping =
        when {
            contentType.contains("json", ignoreCase = true) -> Escaping.JSON
            contentType.contains("x-www-form-urlencoded", ignoreCase = true) -> Escaping.URL
            else -> Escaping.NONE
        }

    private fun escape(
        value: String,
        escaping: Escaping,
    ): String =
        when (escaping) {
            Escaping.NONE -> value
            Escaping.JSON -> JsonText.escape(value)
            Escaping.URL -> URLEncoder.encode(value, Charsets.UTF_8).replace("+", "%20")
            Escaping.HEADER -> headerText(value)
        }

    private fun headerText(value: String): String =
        Normalizer
            .normalize(value, Normalizer.Form.NFD)
            .replace(DIACRITICS, "")
            .replace(Regex("\\s+"), " ")
            .replace(NOT_HEADER_TEXT, "?")
}
