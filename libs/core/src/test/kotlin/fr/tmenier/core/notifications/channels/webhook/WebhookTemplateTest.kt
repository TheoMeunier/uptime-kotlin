package fr.tmenier.core.notifications.channels.webhook

import fr.tmenier.core.notifications.channels.webhook.WebhookTemplate.Escaping
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WebhookTemplateTest {
    private fun render(
        template: String,
        value: String = "",
        escaping: Escaping = Escaping.NONE,
        recovery: Boolean = false,
    ) = WebhookTemplate.render(template, mapOf("message" to value), recovery, escaping)

    @Test
    fun `replaces a variable with or without spaces and leaves the unknown ones`() {
        assertEquals("down down {{other}} {message}", render("{{message}} {{ message }} {{other}} {message}", "down"))
    }

    @Test
    fun `never expands a variable that comes from a value`() {
        assertEquals("{{message}} \$1", render("{{message}}", "{{message}} \$1"))
    }

    @Test
    fun `escapes the values for JSON, a form or URL, and a header`() {
        assertEquals("""{"text":"say \"no\"\n"}""", render("""{"text":"{{message}}"}""", "say \"no\"\n", Escaping.JSON))
        assertEquals("text=a%20%26%20b%2B%C3%A9", render("text={{message}}", "a & b+é", Escaping.URL))
        assertEquals("Degrade: a b ?", render("{{message}}", "Dégradé: a\r\nb 🔴".replace("🔴", "\u20AC"), Escaping.HEADER))
    }

    @Test
    fun `keeps only the section of the current event`() {
        val template = "{{#problem}}trigger: {{message}}{{/problem}}{{#recovery}}resolve{{/recovery}}"

        assertEquals("trigger: down", render(template, "down"))
        assertEquals("resolve", render(template, "up", recovery = true))
    }

    @Test
    fun `picks the escaping from the content type`() {
        assertEquals(Escaping.JSON, WebhookTemplate.bodyEscaping("application/vnd.api+json; charset=utf-8"))
        assertEquals(Escaping.URL, WebhookTemplate.bodyEscaping("application/x-www-form-urlencoded"))
        assertEquals(Escaping.NONE, WebhookTemplate.bodyEscaping("text/plain"))
    }

    @Test
    fun `refuses the headers the HTTP client would refuse`() {
        assertTrue(WebhookHeaders.isValid(mapOf("X-Api-Key" to "secret", "Title" to "{{name}} is {{status}}")))
        assertFalse(WebhookHeaders.isValid(mapOf("Host" to "example.com")))
        assertFalse(WebhookHeaders.isValid(mapOf("X Api" to "a")))
        assertFalse(WebhookHeaders.isValid(mapOf("" to "a")))
        assertFalse(WebhookHeaders.isValid(mapOf("X-Api-Key" to "a\r\nX-Other: b")))
        assertFalse(WebhookHeaders.isValid(mapOf("Title" to "é")))
    }
}
