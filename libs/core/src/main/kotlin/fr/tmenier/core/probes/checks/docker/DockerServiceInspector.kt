package fr.tmenier.core.probes.checks.docker

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.platform.http.HttpClientFactory
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.context.ApplicationScoped
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.concurrent.TimeoutException

@RegisterForReflection
data class DockerServiceState(
    val name: String,
    val global: Boolean,
    val desired: Int,
    val running: Int,
    val pendingStates: Map<String, Int> = emptyMap(),
    val lastTaskError: String? = null,
    val updateState: String? = null,
)

fun interface DockerServiceInspector {
    fun inspect(
        content: ProbeContent.DockerService,
        timeout: Duration,
    ): DockerServiceState
}

@ApplicationScoped
class DockerEngineServiceInspector(
    private val objectMapper: ObjectMapper,
    private val httpClientFactory: HttpClientFactory,
) : DockerServiceInspector {
    override fun inspect(
        content: ProbeContent.DockerService,
        timeout: Duration,
    ): DockerServiceState {
        val serviceName = content.serviceName.trim()
        require(serviceName.isNotEmpty()) { "Service name is required" }
        val deadline = System.nanoTime() + timeout.toNanos()

        val services = fetch(content.dockerHost, "/services?status=true", timeout)
        val service =
            findService(services, serviceName)
                ?: throw IllegalStateException("service \"$serviceName\" not found on ${content.dockerHost.trim()}")
        val id = service.path("ID").asText()

        val filters = objectMapper.writeValueAsString(mapOf("service" to listOf(id)))
        val tasks =
            fetch(
                content.dockerHost,
                "/tasks?filters=${URLEncoder.encode(filters, StandardCharsets.UTF_8)}",
                remaining(deadline, timeout),
            )

        return parseState(service, tasks.filter { it.path("ServiceID").asText(id) == id })
    }

    internal fun findService(
        services: JsonNode,
        reference: String,
    ): JsonNode? {
        val all = services.toList()
        all.firstOrNull { it.path("Spec").path("Name").asText() == reference }?.let { return it }
        all.firstOrNull { it.path("ID").asText() == reference }?.let { return it }
        val byPrefix = all.filter { it.path("ID").asText().startsWith(reference) }
        return byPrefix.singleOrNull()
    }

    internal fun parseState(
        service: JsonNode,
        tasks: List<JsonNode>,
    ): DockerServiceState {
        val spec = service.path("Spec")
        val name = spec.path("Name").asText("").ifBlank { service.path("ID").asText("unknown") }
        val mode = spec.path("Mode")
        require(!mode.has("ReplicatedJob") && !mode.has("GlobalJob")) {
            "service \"$name\" is a Swarm job, not a long-running service (use a push monitor for jobs)"
        }
        val global = mode.has("Global")

        val active = tasks.filter { it.path("DesiredState").asText() == "running" }
        val runningTasks = active.filter { it.path("Status").path("State").asText() == "running" }
        val running = runningTasks.map { slotKey(it, global) }.distinct().size

        val desired =
            service
                .path("ServiceStatus")
                .path("DesiredTasks")
                .takeIf { it.isNumber }
                ?.asInt()
                ?: if (global) {
                    active.map { it.path("NodeID").asText() }.distinct().size
                } else {
                    mode.path("Replicated").path("Replicas").asInt(1)
                }

        val pendingStates =
            active
                .filter { it.path("Status").path("State").asText() != "running" }
                .groupingBy { it.path("Status").path("State").asText("unknown") }
                .eachCount()
                .toSortedMap()

        val lastTaskError =
            tasks
                .filter {
                    it
                        .path("Status")
                        .path("Err")
                        .asText("")
                        .isNotBlank()
                }.maxByOrNull { it.path("Status").path("Timestamp").asText("") }
                ?.path("Status")
                ?.path("Err")
                ?.asText()

        val updateState =
            service
                .path("UpdateStatus")
                .path("State")
                .asText("")
                .takeIf { it in BLOCKED_UPDATE_STATES }

        return DockerServiceState(
            name = name,
            global = global,
            desired = desired,
            running = running,
            pendingStates = pendingStates,
            lastTaskError = lastTaskError,
            updateState = updateState,
        )
    }

    private fun slotKey(
        task: JsonNode,
        global: Boolean,
    ): String =
        if (global) {
            task.path("NodeID").asText()
        } else {
            task
                .path("Slot")
                .takeIf { it.isNumber }
                ?.asText()
                ?: task.path("ID").asText()
        }

    private fun fetch(
        dockerHost: String,
        path: String,
        timeout: Duration,
    ): JsonNode {
        val response = DockerEngineTransport.get(httpClientFactory, dockerHost, path, timeout)
        val message by lazy { DockerEngineTransport.errorMessage(objectMapper, response.body) }
        return when (response.status) {
            200 -> {
                objectMapper.readTree(response.body).also {
                    check(it.isArray) { "unexpected Docker Engine response for $path" }
                }
            }

            503 -> {
                throw IllegalStateException(
                    "Docker host ${dockerHost.trim()} is not a Swarm manager ($message). Point the monitor at a manager node.",
                )
            }

            403 -> {
                throw IllegalStateException(
                    "Docker Engine refused ${path.substringBefore('?')} (HTTP 403: $message). " +
                        "With docker-socket-proxy, enable SERVICES=1 and TASKS=1.",
                )
            }

            else -> {
                throw IllegalStateException("Docker Engine answered HTTP ${response.status}: $message")
            }
        }
    }

    private fun remaining(
        deadline: Long,
        timeout: Duration,
    ): Duration {
        val left = deadline - System.nanoTime()
        if (left <= 0) throw TimeoutException("Docker Engine did not answer within ${timeout.toSeconds()}s")
        return Duration.ofNanos(left)
    }

    private companion object {
        val BLOCKED_UPDATE_STATES = setOf("paused", "rollback_started", "rollback_paused", "rollback_completed")
    }
}
