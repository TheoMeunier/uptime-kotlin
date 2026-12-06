package fr.tmenier.core.probes.checks.http

import com.fasterxml.jackson.databind.ObjectMapper
import fr.tmenier.core.probes.checks.ProbeProtocolAbstract
import fr.tmenier.databases.probes.dtos.ProbeDTO
import fr.tmenier.databases.probes.mappers.ProbeContentMapper
import fr.tmenier.databases.probes.model.HttpAssertionType
import fr.tmenier.databases.probes.model.HttpAuthenticationType
import fr.tmenier.databases.probes.model.HttpStatusCode
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.databases.probes.model.ProbeMonitorLogStatus
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.databases.probes.model.ProbeResult
import fr.tmenier.platform.crypto.EncryptionService
import fr.tmenier.platform.http.HttpClientFactory
import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.Base64

@ApplicationScoped
class ProbeProtocolHttp(
    private val httpClientFactory: HttpClientFactory,
    private val tlsCertificateInspector: TlsCertificateInspector,
    private val objectMapper: ObjectMapper,
    private val encryptionService: EncryptionService,
) : ProbeProtocolAbstract<ProbeContent.Http>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.Http,
        isLastAttempt: Boolean,
    ): ProbeResult {
        // Headers, body and credentials may be stored encrypted (enc:v2:…) or in plain text: never send them encrypted.
        val revealed =
            runCatching { ProbeContentMapper.revealSecrets(content, encryptionService::decryptIfEncrypted) as ProbeContent.Http }
                .getOrElse { error ->
                    return ProbeResult(
                        status = getStatus(false, isLastAttempt, probe),
                        responseTime = 0,
                        message = "HTTP check failed: cannot decrypt the stored headers or credentials (${error.message}), re-enter them",
                        runAt = now(),
                    )
                }
        return runChecks(probe, revealed, isLastAttempt)
    }

    private fun runChecks(
        probe: ProbeDTO,
        content: ProbeContent.Http,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val startedAt = now()
        var tls = TlsInspection.NONE
        val clients = mutableMapOf<Boolean, HttpClient>()
        val timeout = timeoutOf(probe)

        return try {
            val steps = content.steps.ifEmpty { listOf(content.asSingleStep()) }
            val messages = mutableListOf<String>()
            var lastStatusCode: Int? = null
            var lastBody: String? = null

            for ((index, step) in steps.withIndex()) {
                val stepStartedAt = now()
                val followRedirects = step.followRedirects ?: content.followRedirects
                val client =
                    clients.getOrPut(followRedirects) {
                        httpClientFactory.create(followRedirects, content.ignoreCertificateErrors, timeout)
                    }
                val response = executeStep(client, content, step, timeout)
                val latency = getResponseTime(stepStartedAt)
                lastStatusCode = response.statusCode()
                lastBody = response.body()

                val allowedCodes = step.httpCodeAllowed.ifEmpty { content.httpCodeAllowed }
                require(checkIfStatusCodeIsValid(allowedCodes, response.statusCode())) {
                    "${step.name}: unexpected HTTP status ${response.statusCode()}"
                }
                val maxLatency = step.maxLatencyMs ?: content.maxLatencyMs
                require(maxLatency == null || latency <= maxLatency) {
                    "${step.name}: latency ${latency}ms exceeds ${maxLatency}ms"
                }
                checkAssertions(step.name, step.assertions.ifEmpty { content.assertions }, response)
                tls = tls.merge(tlsCertificateInspector.inspect(probe, content, step))
                tls.failure?.let { throw IllegalArgumentException(it) }
                messages += "${index + 1}/${steps.size} ${step.name}: HTTP ${response.statusCode()} in $latency ms"
            }

            ProbeResult(
                status = getStatus(true, isLastAttempt, probe),
                responseTime = getResponseTime(startedAt),
                message = messages.joinToString("; "),
                runAt = startedAt,
                statusCode = lastStatusCode,
                responseBody = lastBody,
                tlsExpiresAt = tls.expiresAt,
                tlsCheckedAt = tls.checkedAt,
            )
        } catch (e: Exception) {
            ProbeResult(
                status = getStatus(false, isLastAttempt, probe),
                responseTime = getResponseTime(startedAt),
                message = "HTTP check failed: ${e.describe()}",
                runAt = startedAt,
                tlsExpiresAt = tls.expiresAt,
                tlsCheckedAt = tls.checkedAt,
            )
        } finally {
            clients.values.forEach(HttpClient::close)
        }
    }

    private fun executeStep(
        client: HttpClient,
        content: ProbeContent.Http,
        step: ProbeContent.HttpStep,
        timeout: Duration,
    ): HttpResponse<String> {
        val request = HttpRequest.newBuilder().uri(URI(step.url)).timeout(timeout)
        (content.headers + step.headers).forEach(request::header)
        applyAuthentication(request, step.authentication ?: content.authentication)
        val publisher = step.body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody()
        request.method(step.method.name, publisher)
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun applyAuthentication(
        request: HttpRequest.Builder,
        authentication: ProbeContent.HttpAuthentication?,
    ) {
        when (authentication?.type) {
            HttpAuthenticationType.BASIC -> {
                require(!authentication.username.isNullOrBlank() && authentication.password != null) {
                    "Basic authentication requires a username and password"
                }
                val value = "${authentication.username}:${authentication.password}"
                val encoded = Base64.getEncoder().encodeToString(value.toByteArray(StandardCharsets.UTF_8))
                request.header("Authorization", "Basic $encoded")
            }

            HttpAuthenticationType.BEARER -> {
                require(!authentication.token.isNullOrBlank()) { "Bearer authentication requires a token" }
                request.header("Authorization", "Bearer ${authentication.token}")
            }

            null -> Unit
        }
    }

    private fun checkAssertions(
        stepName: String,
        assertions: List<ProbeContent.HttpAssertion>,
        response: HttpResponse<String>,
    ) {
        assertions.forEach { assertion ->
            val matches =
                when (assertion.type) {
                    HttpAssertionType.TEXT_CONTAINS -> response.body().contains(assertion.expected)
                    HttpAssertionType.RESPONSE_HEADER_EQUALS ->
                        assertion.header?.let { response.headers().firstValue(it).orElse(null) } == assertion.expected

                    HttpAssertionType.JSON_EQUALS -> {
                        val path = requireNotNull(assertion.path) { "JSON assertion requires a path" }
                        val root = objectMapper.readTree(response.body())
                        val pointer = if (path.startsWith("/")) path else "/${path.replace('.', '/')}"
                        root.at(pointer).let { node -> !node.isMissingNode && node.asText() == assertion.expected }
                    }
                }
            require(matches) { "$stepName: ${assertion.type} assertion failed" }
        }
    }

    private fun ProbeContent.Http.asSingleStep() =
        ProbeContent.HttpStep(
            name = "Request",
            url = url,
            method = method,
            headers = headers,
            body = body,
            authentication = authentication,
            httpCodeAllowed = httpCodeAllowed,
            assertions = assertions,
            followRedirects = followRedirects,
            maxLatencyMs = maxLatencyMs,
        )

    private fun checkIfStatusCodeIsValid(
        httpCodeAllowed: List<HttpStatusCode>,
        statusCode: Int,
    ): Boolean =
        httpCodeAllowed.any { allowedCode ->
            if (allowedCode.value.contains("-")) {
                val (start, end) = allowedCode.value.split("-").map(String::toInt)
                statusCode in start..end
            } else {
                allowedCode.value.toInt() == statusCode
            }
        }

    private fun getStatus(
        isSuccess: Boolean,
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus =
        when {
            isSuccess -> ProbeMonitorLogStatus.SUCCESS
            isLastAttempt || probe.status == ProbeMonitorLogStatus.FAILURE -> ProbeMonitorLogStatus.FAILURE
            else -> ProbeMonitorLogStatus.WARNING
        }

    override val protocol = ProbeProtocol.HTTP
}
