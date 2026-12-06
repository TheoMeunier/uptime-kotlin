package fr.tmenier.core.probes.checks.http

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.sun.net.httpserver.HttpServer
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.model.HttpAssertionType
import fr.tmenier.databases.probes.model.HttpAuthenticationType
import fr.tmenier.databases.probes.model.HttpMethod
import fr.tmenier.databases.probes.model.HttpStatusCode
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.DefaultHttpClientFactory
import fr.tmenier.platform.http.HttpClientFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.net.http.HttpClient
import java.nio.charset.StandardCharsets
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class ProbeProtocolHttpTest {
    private var server: HttpServer? = null
    private val encryption = EncryptionService("0123456789abcdef0123456789abcdef")

    @AfterEach
    fun stopServer() {
        server?.stop(0)
    }

    @Test
    fun `executes an authenticated scenario and validates response content`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/first") { exchange ->
                    assertEquals("POST", exchange.requestMethod)
                    assertEquals("Bearer secret", exchange.requestHeaders.getFirst("Authorization"))
                    assertEquals("probe", exchange.requestHeaders.getFirst("X-Test"))
                    assertEquals("payload", exchange.requestBody.bufferedReader().readText())
                    val response = "{\"status\":\"ok\"}".toByteArray()
                    exchange.responseHeaders.add("X-Result", "ready")
                    exchange.sendResponseHeaders(200, response.size.toLong())
                    exchange.responseBody.use { it.write(response) }
                }
                start()
            }

        val content =
            defaultContent().copy(
                headers = mapOf("X-Test" to "probe"),
                authentication =
                    ProbeContent.HttpAuthentication(
                        type = HttpAuthenticationType.BEARER,
                        token = "secret",
                    ),
                steps =
                    listOf(
                        ProbeContent.HttpStep(
                            name = "API",
                            url = url("/first"),
                            method = HttpMethod.POST,
                            body = "payload",
                            assertions =
                                listOf(
                                    ProbeContent.HttpAssertion(
                                        HttpAssertionType.JSON_EQUALS,
                                        expected = "ok",
                                        path = "status",
                                    ),
                                    ProbeContent.HttpAssertion(
                                        HttpAssertionType.RESPONSE_HEADER_EQUALS,
                                        expected = "ready",
                                        header = "X-Result",
                                    ),
                                ),
                        ),
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(200, result.statusCode)
        assertTrue(result.message.contains("1/1 API"))
    }

    @Test
    fun `sends basic credentials when the Probe requires authentication`() {
        var authorization: String? = null
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/basic") { exchange ->
                    authorization = exchange.requestHeaders.getFirst("Authorization")
                    exchange.sendResponseHeaders(204, -1)
                    exchange.close()
                }
                start()
            }
        val content =
            defaultContent().copy(
                url = url("/basic"),
                httpCodeAllowed = listOf(HttpStatusCode.NO_CONTENT),
                authentication =
                    ProbeContent.HttpAuthentication(
                        type = HttpAuthenticationType.BASIC,
                        username = "monitor",
                        password = "secret",
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        val encoded = Base64.getEncoder().encodeToString("monitor:secret".toByteArray(StandardCharsets.UTF_8))
        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals("Basic $encoded", authorization)
    }

    @Test
    fun `decrypts stored headers, body and credentials before sending them`() {
        var authorization: String? = null
        var stepHeader: String? = null
        var stepBody: String? = null
        var stepToken: String? = null
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/encrypted") { exchange ->
                    authorization = exchange.requestHeaders.getFirst("Authorization")
                    stepHeader = exchange.requestHeaders.getFirst("X-Api-Key")
                    exchange.requestBody.readBytes()
                    exchange.sendResponseHeaders(204, -1)
                    exchange.close()
                }
                createContext("/step") { exchange ->
                    stepToken = exchange.requestHeaders.getFirst("Authorization")
                    stepBody = exchange.requestBody.readBytes().decodeToString()
                    exchange.sendResponseHeaders(204, -1)
                    exchange.close()
                }
                start()
            }
        val content =
            defaultContent().copy(
                url = url("/encrypted"),
                httpCodeAllowed = listOf(HttpStatusCode.NO_CONTENT),
                headers = mapOf("X-Api-Key" to encryption.encrypt("key-secret")),
                authentication =
                    ProbeContent.HttpAuthentication(
                        type = HttpAuthenticationType.BASIC,
                        username = "monitor",
                        password = encryption.encrypt("secret"),
                    ),
                steps =
                    listOf(
                        ProbeContent.HttpStep(
                            name = "first",
                            url = url("/encrypted"),
                            httpCodeAllowed = listOf(HttpStatusCode.NO_CONTENT),
                        ),
                        ProbeContent.HttpStep(
                            name = "second",
                            url = url("/step"),
                            method = HttpMethod.POST,
                            body = encryption.encrypt("body-secret"),
                            httpCodeAllowed = listOf(HttpStatusCode.NO_CONTENT),
                            authentication =
                                ProbeContent.HttpAuthentication(
                                    type = HttpAuthenticationType.BEARER,
                                    token = encryption.encrypt("token-secret"),
                                ),
                        ),
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        val encoded = Base64.getEncoder().encodeToString("monitor:secret".toByteArray(StandardCharsets.UTF_8))
        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status, result.message)
        assertEquals("Basic $encoded", authorization)
        assertEquals("key-secret", stepHeader)
        assertEquals("body-secret", stepBody)
        assertEquals("Bearer token-secret", stepToken)
    }

    @Test
    fun `fails without calling the target when a stored secret cannot be decrypted`() {
        val calls = AtomicInteger()
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/") { exchange ->
                    calls.incrementAndGet()
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val otherKey = EncryptionService("fedcba9876543210fedcba9876543210")
        val content = defaultContent().copy(headers = mapOf("X-Api-Key" to otherKey.encrypt("key-secret")))

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("cannot decrypt"), result.message)
        assertEquals(0, calls.get())
    }

    @Test
    fun `executes a Probe without authentication and validates text content`() {
        var authorization: String? = "not-called"
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/public") { exchange ->
                    authorization = exchange.requestHeaders.getFirst("Authorization")
                    val response = "service is healthy".toByteArray()
                    exchange.sendResponseHeaders(200, response.size.toLong())
                    exchange.responseBody.use { it.write(response) }
                }
                start()
            }
        val content =
            defaultContent().copy(
                url = url("/public"),
                authentication = null,
                assertions =
                    listOf(
                        ProbeContent.HttpAssertion(
                            type = HttpAssertionType.TEXT_CONTAINS,
                            expected = "healthy",
                        ),
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(null, authorization)
    }

    @Test
    fun `fails when redirects are disabled and redirect status is not allowed`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/redirect") { exchange ->
                    exchange.responseHeaders.add("Location", url("/target"))
                    exchange.sendResponseHeaders(302, -1)
                    exchange.close()
                }
                createContext("/target") { exchange ->
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val content = defaultContent().copy(url = url("/redirect"), followRedirects = false)

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("unexpected HTTP status 302"))
    }

    @Test
    fun `follows redirects when enabled`() {
        val targetCalls = AtomicInteger()
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/redirect") { exchange ->
                    exchange.responseHeaders.add("Location", url("/target"))
                    exchange.sendResponseHeaders(302, -1)
                    exchange.close()
                }
                createContext("/target") { exchange ->
                    targetCalls.incrementAndGet()
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val content = defaultContent().copy(url = url("/redirect"), followRedirects = true)

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(1, targetCalls.get())
    }

    @Test
    fun `fails when response latency exceeds the configured threshold`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/slow") { exchange ->
                    Thread.sleep(75)
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val content = defaultContent().copy(url = url("/slow"), maxLatencyMs = 10)

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(result.message.contains("exceeds 10ms"))
    }

    @Test
    fun `honours the probe timeout against a slow server`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/very-slow") { exchange ->
                    Thread.sleep(3_000)
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val factory = RecordingHttpClientFactory()
        val content = defaultContent().copy(url = url("/very-slow"))

        val startedAt = System.nanoTime()
        val result = executor(factory).execute(probe(content, timeout = 1), content, true)
        val elapsedMs = Duration.ofNanos(System.nanoTime() - startedAt).toMillis()

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertTrue(elapsedMs < 2_500, "expected the 1 s timeout to fire, took ${elapsedMs}ms")
        assertEquals(listOf(Duration.ofSeconds(1)), factory.connectTimeouts)
    }

    @Test
    fun `stops a scenario after the first failing step`() {
        val secondStepCalls = AtomicInteger()
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/failure") { exchange ->
                    exchange.sendResponseHeaders(500, -1)
                    exchange.close()
                }
                createContext("/second") { exchange ->
                    secondStepCalls.incrementAndGet()
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val content =
            defaultContent().copy(
                steps =
                    listOf(
                        ProbeContent.HttpStep(name = "Failure", url = url("/failure")),
                        ProbeContent.HttpStep(name = "Second", url = url("/second")),
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals(0, secondStepCalls.get())
        assertTrue(result.message.contains("Failure: unexpected HTTP status 500"))
    }

    @Test
    fun `executes every step of a successful scenario in order`() {
        val calls = mutableListOf<String>()
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/first-step") { exchange ->
                    calls += "first"
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                createContext("/second-step") { exchange ->
                    calls += "second"
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
                start()
            }
        val content =
            defaultContent().copy(
                steps =
                    listOf(
                        ProbeContent.HttpStep(name = "First", url = url("/first-step")),
                        ProbeContent.HttpStep(name = "Second", url = url("/second-step")),
                    ),
            )

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(listOf("first", "second"), calls)
        assertTrue(result.message.contains("1/2 First"))
        assertTrue(result.message.contains("2/2 Second"))
    }

    @Test
    fun `a check without TLS reports no certificate, and never opens a handshake`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/plain") { exchange ->
                    exchange.sendResponseHeaders(204, -1)
                    exchange.close()
                }
                start()
            }
        val content =
            defaultContent().copy(
                url = url("/plain"),
                httpCodeAllowed = listOf(HttpStatusCode.NO_CONTENT),
            )

        val result = executor().execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertNull(result.tlsExpiresAt)
        assertNull(result.tlsCheckedAt)
    }

    @Test
    fun `reuses one client across the steps of a check and closes it afterwards`() {
        server = okServer("/one", "/two")
        val content =
            defaultContent().copy(
                steps =
                    listOf(
                        ProbeContent.HttpStep(name = "One", url = url("/one")),
                        ProbeContent.HttpStep(name = "Two", url = url("/two")),
                    ),
            )
        val factory = RecordingHttpClientFactory()

        val result = executor(factory).execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(1, factory.clients.size)
        assertTrue(factory.clients.all(HttpClient::isTerminated))
    }

    @Test
    fun `closes the client when a step fails`() {
        server =
            HttpServer.create(InetSocketAddress(0), 0).apply {
                createContext("/failure") { exchange ->
                    exchange.sendResponseHeaders(500, -1)
                    exchange.close()
                }
                start()
            }
        val content = defaultContent().copy(url = url("/failure"))
        val factory = RecordingHttpClientFactory()

        val result = executor(factory).execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals(1, factory.clients.size)
        assertTrue(factory.clients.all(HttpClient::isTerminated))
    }

    @Test
    fun `closes the client when the target is unreachable`() {
        val content = defaultContent().copy(url = "http://localhost:1/unreachable")
        val factory = RecordingHttpClientFactory()

        val result = executor(factory).execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.FAILURE, result.status)
        assertEquals(1, factory.clients.size)
        assertTrue(factory.clients.all(HttpClient::isTerminated))
    }

    @Test
    fun `uses one client per redirect policy and closes both`() {
        server = okServer("/follow", "/no-follow")
        val content =
            defaultContent().copy(
                steps =
                    listOf(
                        ProbeContent.HttpStep(name = "Follow", url = url("/follow"), followRedirects = true),
                        ProbeContent.HttpStep(name = "No follow", url = url("/no-follow"), followRedirects = false),
                    ),
            )
        val factory = RecordingHttpClientFactory()

        val result = executor(factory).execute(probe(content), content, true)

        assertEquals(ProbeMonitorLogStatus.SUCCESS, result.status)
        assertEquals(listOf(true, false), factory.redirectPolicies)
        assertTrue(factory.clients.all(HttpClient::isTerminated))
    }

    private fun okServer(vararg paths: String) =
        HttpServer.create(InetSocketAddress(0), 0).apply {
            paths.forEach { path ->
                createContext(path) { exchange ->
                    exchange.sendResponseHeaders(200, -1)
                    exchange.close()
                }
            }
            start()
        }

    /** Delegates to the production factory and keeps every client it hands out. */
    private class RecordingHttpClientFactory : HttpClientFactory {
        private val delegate = DefaultHttpClientFactory()
        val clients = mutableListOf<HttpClient>()
        val redirectPolicies = mutableListOf<Boolean>()
        val connectTimeouts = mutableListOf<Duration>()

        override fun create(
            followRedirects: Boolean,
            ignoreCertificateErrors: Boolean,
            connectTimeout: Duration,
        ): HttpClient {
            redirectPolicies += followRedirects
            connectTimeouts += connectTimeout
            return delegate.create(followRedirects, ignoreCertificateErrors, connectTimeout).also(clients::add)
        }
    }

    private fun executor(httpClientFactory: HttpClientFactory = RecordingHttpClientFactory()): ProbeProtocolHttp {
        val sslCertificateService = SslCertificateService()

        return ProbeProtocolHttp(
            httpClientFactory = httpClientFactory,
            tlsCertificateInspector = TlsCertificateInspector(sslCertificateService, Clock.systemUTC()),
            objectMapper = jacksonObjectMapper(),
            encryptionService = encryption,
        )
    }

    private fun defaultContent() =
        ProbeContent.Http(
            url = url("/"),
            notificationCertified = false,
            ignoreCertificateErrors = false,
            httpCodeAllowed = listOf(HttpStatusCode.OK),
        )

    private fun probe(
        content: ProbeContent.Http,
        timeout: Int = 5,
    ) = ProbeDTO(
        id = UUID.randomUUID(),
        name = "HTTP test",
        interval = 60,
        timeout = timeout,
        retry = 1,
        intervalRetry = 1,
        enabled = true,
        protocol = ProbeProtocol.HTTP,
        description = null,
        lastRun = null,
        status = ProbeMonitorLogStatus.SUCCESS,
        content = content,
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )

    private fun url(path: String) = "http://localhost:${server?.address?.port ?: 0}$path"
}
