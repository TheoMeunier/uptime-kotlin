package fr.tmenier.core.probes.checks.mqtt

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class MqttUrlTest {
    @Test
    fun `uses the default port of each scheme`() {
        assertEquals(1883, MqttUrl.parse("mqtt://broker").port)
        assertEquals(8883, MqttUrl.parse("mqtts://broker").port)
        assertEquals(80, MqttUrl.parse("ws://broker").port)
        assertEquals(443, MqttUrl.parse("wss://broker").port)
    }

    @Test
    fun `derives TLS and WebSocket from the scheme`() {
        val wss = MqttUrl.parse(" WSS://broker.example.com:8084/mqtt ")

        assertTrue(wss.tls)
        assertTrue(wss.webSocket)
        assertEquals("wss://broker.example.com:8084/mqtt", wss.webSocketUri().toString())

        val mqtt = MqttUrl.parse("mqtt://10.0.0.5:1884")
        assertFalse(mqtt.tls)
        assertFalse(mqtt.webSocket)
        assertEquals("10.0.0.5", mqtt.host)
        assertEquals(1884, mqtt.port)
    }

    @Test
    fun `keeps the WebSocket path and defaults it to slash`() {
        assertEquals("/", MqttUrl.parse("ws://broker:9001").path)
        assertEquals("/mqtt", MqttUrl.parse("ws://broker:9001/mqtt").path)
    }

    @Test
    fun `accepts IPv6 hosts`() {
        val url = MqttUrl.parse("mqtt://[::1]:1883")

        assertEquals("::1", url.host)
        assertEquals("mqtt://[::1]:1883", url.toString())
    }

    @Test
    fun `rejects other schemes, missing hosts, credentials and invalid ports`() {
        listOf("http://broker", "tcp://broker", "broker:1883", "mqtt://", "mqtt://user:pass@broker", "mqtt://broker:70000")
            .forEach { url -> assertThrows<IllegalArgumentException>(url) { MqttUrl.parse(url) } }
    }
}
