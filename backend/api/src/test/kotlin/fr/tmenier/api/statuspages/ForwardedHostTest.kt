package fr.tmenier.api.statuspages

import fr.tmenier.api.deployments.TrustedProxyProfile
import fr.tmenier.api.deployments.UntrustedProxyProfile
import fr.tmenier.api.statuspages.actions.SaveStatusPageAction
import fr.tmenier.api.statuspages.domains.CustomDomainRegistry
import fr.tmenier.api.statuspages.requests.SaveStatusPageRequest
import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import jakarta.inject.Inject
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.util.UUID

abstract class ForwardedHostTestBase {
    @Inject
    lateinit var fixtures: StatusPageFixtures

    @Inject
    lateinit var storePage: SaveStatusPageAction

    @Inject
    lateinit var registry: CustomDomainRegistry

    private val createdPages = mutableListOf<UUID>()

    @AfterEach
    fun cleanUp() {
        createdPages.forEach(fixtures::deletePage)
        registry.reload()
    }

    protected fun domain() = "it-${UUID.randomUUID().toString().take(8)}.example.com"

    protected fun page(domain: String): String {
        val slug = "it-fwd-${UUID.randomUUID().toString().take(8)}"
        val request =
            SaveStatusPageRequest().apply {
                this.slug = slug
                title = slug
                isPrivate = false
                customDomain = domain
            }
        storePage.execute(request).also(createdPages::add)
        return slug
    }
}

@QuarkusTest
@TestProfile(TrustedProxyProfile::class)
class TrustedProxyForwardedHostTest : ForwardedHostTestBase() {
    @Test
    fun `a trusted proxy chooses the host with X-Forwarded-Host`() {
        val domain = domain()
        val slug = page(domain)

        given()
            .header("X-Forwarded-Host", domain)
            .get("/api/status-domains/resolve")
            .then()
            .statusCode(200)
            .body("slug", equalTo(slug))
        given()
            .header("X-Forwarded-Host", domain)
            .get("/api/probes")
            .then()
            .statusCode(404)
    }
}

@QuarkusTest
@TestProfile(UntrustedProxyProfile::class)
class UntrustedProxyForwardedHostTest : ForwardedHostTestBase() {
    @Test
    fun `X-Forwarded-Host from an address outside the trusted proxies is ignored`() {
        val domain = domain()
        page(domain)

        given()
            .header("X-Forwarded-Host", domain)
            .get("/api/status-domains/resolve")
            .then()
            .statusCode(404)
        given()
            .header("Host", domain)
            .get("/api/status-domains/resolve")
            .then()
            .statusCode(200)
    }
}
