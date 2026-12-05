package fr.tmenier.core.probes.checks.docker

import com.fasterxml.jackson.databind.ObjectMapper
import com.sun.net.httpserver.HttpServer
import fr.tmenier.databases.probes.model.ProbeContent
import fr.tmenier.platform.http.DefaultHttpClientFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.time.Duration

class DockerServiceInspectorTest {
    private val mapper = ObjectMapper()
    private val inspector = DockerEngineServiceInspector(mapper, DefaultHttpClientFactory())
    private val cleanups = mutableListOf<() -> Unit>()

    @AfterEach
    fun cleanup() = cleanups.forEach { runCatching { it() } }

    @Test
    fun `finds a service by exact name, ID or unique ID prefix`() {
        val services = mapper.readTree("""[${service("abc123", "web")},${service("abd999", "web-api")}]""")

        assertEquals("abc123", inspector.findService(services, "web")?.path("ID")?.asText())
        assertEquals("abd999", inspector.findService(services, "abd999")?.path("ID")?.asText())
        assertEquals("abc123", inspector.findService(services, "abc")?.path("ID")?.asText())
        assertNull(inspector.findService(services, "ab"))
        assertNull(inspector.findService(services, "we"))
    }

    @Test
    fun `counts running replicas once per slot`() {
        val tasks =
            listOf(
                task(slot = 1, state = "running"),
                task(slot = 1, state = "running"),
                task(slot = 2, state = "starting"),
                task(slot = 3, state = "pending"),
                task(slot = 3, state = "rejected", desired = "shutdown", err = "no suitable node", at = "2026-11-30T10:00:00Z"),
                task(slot = 2, state = "failed", desired = "shutdown", err = "task: non-zero exit (1)", at = "2026-11-30T11:00:00Z"),
            )

        val state = inspector.parseState(mapper.readTree(service("abc123", "web", replicas = 3, desiredTasks = 3)), tasks)

        assertEquals(DockerServiceState("web", false, 3, 1, mapOf("pending" to 1, "starting" to 1), "task: non-zero exit (1)"), state)
    }

    @Test
    fun `falls back to the spec when ServiceStatus is missing`() {
        val replicated = inspector.parseState(mapper.readTree(service("a", "web", replicas = 4)), emptyList())
        assertEquals(4, replicated.desired)

        val global =
            inspector.parseState(
                mapper.readTree("""{"ID":"g","Spec":{"Name":"agent","Mode":{"Global":{}}}}"""),
                listOf(task(node = "n1", state = "running"), task(node = "n2", state = "preparing")),
            )
        assertTrue(global.global)
        assertEquals(2, global.desired)
        assertEquals(1, global.running)
    }

    @Test
    fun `reports blocked updates and rejects Swarm jobs`() {
        val paused =
            inspector.parseState(
                mapper.readTree(
                    """{"ID":"a","Spec":{"Name":"web","Mode":{"Replicated":{"Replicas":1}}},"UpdateStatus":{"State":"paused"}}""",
                ),
                emptyList(),
            )
        assertEquals("paused", paused.updateState)

        val completed =
            inspector.parseState(
                mapper.readTree(
                    """{"ID":"a","Spec":{"Name":"web","Mode":{"Replicated":{"Replicas":1}}},"UpdateStatus":{"State":"completed"}}""",
                ),
                emptyList(),
            )
        assertNull(completed.updateState)

        assertThrows<IllegalArgumentException> {
            inspector.parseState(mapper.readTree("""{"ID":"j","Spec":{"Name":"job","Mode":{"ReplicatedJob":{}}}}"""), emptyList())
        }
    }

    @Test
    fun `reads services and tasks over TCP`() {
        var tasksQuery = ""
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/services") { exchange ->
            respond(exchange, 200, "[${service("abc123", "web", replicas = 2, desiredTasks = 2)}]")
        }
        server.createContext("/tasks") { exchange ->
            tasksQuery = URLDecoder.decode(exchange.requestURI.rawQuery, StandardCharsets.UTF_8)
            respond(
                exchange,
                200,
                "[" +
                    listOf(
                        task(slot = 1, state = "running"),
                        task(slot = 2, state = "running"),
                        task(slot = 9, state = "running", serviceId = "other"),
                    ).joinToString(",") { it.toString() } + "]",
            )
        }
        server.start()
        cleanups += { server.stop(0) }

        val state = inspector.inspect(content("web", "tcp://127.0.0.1:${server.address.port}"), Duration.ofSeconds(5))

        assertEquals("""filters={"service":["abc123"]}""", tasksQuery)
        assertEquals(2, state.desired)
        assertEquals(2, state.running)
        assertFalse(state.global)
    }

    @Test
    fun `explains missing services, non-manager nodes and proxy restrictions`() {
        var status = 200
        var body = "[]"
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/services") { exchange -> respond(exchange, status, body) }
        server.start()
        cleanups += { server.stop(0) }
        val host = "tcp://127.0.0.1:${server.address.port}"

        val missing = assertThrows<IllegalStateException> { inspector.inspect(content("ghost", host), Duration.ofSeconds(5)) }
        assertTrue(missing.message!!.contains("service \"ghost\" not found"), missing.message)

        status = 503
        body = """{"message":"This node is not a swarm manager."}"""
        val worker = assertThrows<IllegalStateException> { inspector.inspect(content("web", host), Duration.ofSeconds(5)) }
        assertTrue(worker.message!!.contains("is not a Swarm manager"), worker.message)

        status = 403
        body = "Forbidden"
        val proxy = assertThrows<IllegalStateException> { inspector.inspect(content("web", host), Duration.ofSeconds(5)) }
        assertTrue(proxy.message!!.contains("SERVICES=1 and TASKS=1"), proxy.message)
    }

    private fun respond(
        exchange: com.sun.net.httpserver.HttpExchange,
        status: Int,
        body: String,
    ) {
        val bytes = body.toByteArray()
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun content(
        name: String,
        host: String,
    ) = ProbeContent.DockerService(serviceName = name, dockerHost = host)

    private fun service(
        id: String,
        name: String,
        replicas: Int = 1,
        desiredTasks: Int? = null,
    ): String {
        val status = desiredTasks?.let { ""","ServiceStatus":{"RunningTasks":0,"DesiredTasks":$it}""" }.orEmpty()
        return """{"ID":"$id","Spec":{"Name":"$name","Mode":{"Replicated":{"Replicas":$replicas}}}$status}"""
    }

    private fun task(
        slot: Int? = null,
        node: String = "node-1",
        state: String,
        desired: String = "running",
        err: String? = null,
        at: String = "2026-11-30T09:00:00Z",
        serviceId: String = "abc123",
    ) = mapper.readTree(
        """{"ServiceID":"$serviceId","NodeID":"$node",${slot?.let { "\"Slot\":$it," }.orEmpty()}""" +
            """"DesiredState":"$desired","Status":{"Timestamp":"$at","State":"$state"${err?.let { ",\"Err\":\"$it\"" }.orEmpty()}}}""",
    )
}
