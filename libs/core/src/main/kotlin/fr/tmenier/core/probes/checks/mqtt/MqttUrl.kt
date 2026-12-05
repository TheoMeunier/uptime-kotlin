package fr.tmenier.core.probes.checks.mqtt

import java.net.URI
import java.net.URISyntaxException

data class MqttUrl(
    val scheme: String,
    val host: String,
    val port: Int,
    val path: String,
) {
    val tls: Boolean get() = scheme == "mqtts" || scheme == "wss"

    val webSocket: Boolean get() = scheme == "ws" || scheme == "wss"

    fun webSocketUri(): URI = URI(scheme, null, host, port, path, null, null)

    override fun toString(): String {
        val printableHost = if (host.contains(':')) "[$host]" else host
        val suffix = if (webSocket) path else ""
        return "$scheme://$printableHost:$port$suffix"
    }

    companion object {
        private val DEFAULT_PORTS = mapOf("mqtt" to 1883, "mqtts" to 8883, "ws" to 80, "wss" to 443)

        val SCHEMES: Set<String> = DEFAULT_PORTS.keys

        fun parse(url: String): MqttUrl {
            val uri =
                try {
                    URI(url.trim())
                } catch (error: URISyntaxException) {
                    throw IllegalArgumentException("Invalid MQTT URL: ${error.reason}")
                }
            val scheme = uri.scheme?.lowercase()
            require(scheme in SCHEMES) { "MQTT URL must start with mqtt://, mqtts://, ws:// or wss://" }
            val host = uri.host?.removePrefix("[")?.removeSuffix("]")
            require(!host.isNullOrBlank()) { "MQTT URL must contain a hostname" }
            require(uri.port == -1 || uri.port in 1..65535) { "MQTT port must be between 1 and 65535" }
            require(uri.userInfo == null) { "Put the credentials in the username and password fields, not in the URL" }

            val port = if (uri.port == -1) DEFAULT_PORTS.getValue(scheme!!) else uri.port
            val path = uri.path?.takeIf { it.isNotEmpty() } ?: "/"
            return MqttUrl(scheme!!, host, port, path)
        }
    }
}
