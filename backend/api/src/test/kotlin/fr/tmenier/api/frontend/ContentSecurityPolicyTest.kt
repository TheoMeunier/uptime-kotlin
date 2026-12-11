package fr.tmenier.api.frontend

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File

class ContentSecurityPolicyTest {
    private val directives =
        FrontendRouter.CONTENT_SECURITY_POLICY
            .split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .associate { it.substringBefore(' ') to it.substringAfter(' ') }

    @Test
    fun `scripts are limited to the bundle`() {
        assertEquals("'self'", directives["script-src"])
        assertFalse(FrontendRouter.CONTENT_SECURITY_POLICY.contains("unsafe-eval"))
    }

    @Test
    fun `framing follows X-Frame-Options SAMEORIGIN`() {
        assertEquals("'self'", directives["frame-ancestors"])
    }

    @Test
    fun `plugins and base tag hijacking are blocked`() {
        assertEquals("'none'", directives["object-src"])
        assertEquals("'self'", directives["base-uri"])
    }

    @Test
    fun `the front nginx image sends the same policy`() {
        val snippet = File(NGINX_SNIPPET)
        assumeTrue(snippet.isFile, "$NGINX_SNIPPET not found from ${File("").absolutePath}")

        val nginxPolicy =
            Regex("""add_header\s+Content-Security-Policy\s+"([^"]+)"""")
                .find(snippet.readText())
                ?.groupValues
                ?.get(1)

        assertEquals(FrontendRouter.CONTENT_SECURITY_POLICY, nginxPolicy)
    }

    private companion object {
        // Gradle runs tests from the module directory (backend/api).
        const val NGINX_SNIPPET = "../../apps/app/docker/security-headers.conf"
    }
}
