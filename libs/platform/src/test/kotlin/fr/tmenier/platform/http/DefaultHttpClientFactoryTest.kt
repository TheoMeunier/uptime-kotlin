package fr.tmenier.platform.http

import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path
import java.security.KeyStore
import java.time.Duration
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLHandshakeException
import kotlin.io.path.inputStream

class DefaultHttpClientFactoryTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun `accepts a certificate that does not match the host when certificate errors are ignored`() {
        val keyStore = selfSigned("-dname", "CN=nas.example")

        assertEquals(200, statusOf(keyStore, ignoreCertificateErrors = true))
    }

    @Test
    fun `accepts a certificate signed with a disabled algorithm when certificate errors are ignored`() {
        val keyStore = selfSigned("-dname", "CN=127.0.0.1", "-ext", "san=ip:127.0.0.1", "-sigalg", "MD5withRSA")

        assertEquals(200, statusOf(keyStore, ignoreCertificateErrors = true))
    }

    @Test
    fun `rejects a self-signed certificate by default`() {
        val keyStore = selfSigned("-dname", "CN=127.0.0.1", "-ext", "san=ip:127.0.0.1")

        assertThrows(SSLHandshakeException::class.java) { statusOf(keyStore, ignoreCertificateErrors = false) }
    }

    private fun statusOf(
        keyStore: KeyStore,
        ignoreCertificateErrors: Boolean,
    ): Int {
        val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.httpsConfigurator = HttpsConfigurator(serverContext(keyStore))
        server.createContext("/") { exchange ->
            exchange.sendResponseHeaders(200, -1)
            exchange.close()
        }
        server.start()

        return try {
            DefaultHttpClientFactory().create(false, ignoreCertificateErrors, TIMEOUT).use { client ->
                val request = HttpRequest.newBuilder(URI("https://127.0.0.1:${server.address.port}/")).timeout(TIMEOUT).build()
                client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode()
            }
        } finally {
            server.stop(0)
        }
    }

    private fun serverContext(keyStore: KeyStore): SSLContext {
        val keyManagers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        keyManagers.init(keyStore, PASSWORD.toCharArray())
        return SSLContext.getInstance("TLS").apply { init(keyManagers.keyManagers, null, null) }
    }

    /** Generated with the keytool of the running JDK, so that no private key is committed. */
    private fun selfSigned(vararg options: String): KeyStore {
        val file = directory.resolve("server.p12")
        val keytool = Path.of(System.getProperty("java.home"), "bin", "keytool").toString()
        val command =
            listOf(keytool, "-genkeypair", "-alias", "server", "-keyalg", "RSA", "-keysize", "2048") +
                listOf("-storetype", "PKCS12", "-keystore", file.toString(), "-storepass", PASSWORD) +
                options
        val process =
            ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(directory.resolve("keytool.log").toFile())
                .start()
        assertTrue(process.waitFor(30, TimeUnit.SECONDS), "keytool timed out")
        assertEquals(0, process.exitValue(), "keytool failed")

        return KeyStore.getInstance("PKCS12").apply { file.inputStream().use { load(it, PASSWORD.toCharArray()) } }
    }

    private companion object {
        const val PASSWORD = "changeit"
        val TIMEOUT: Duration = Duration.ofSeconds(10)
    }
}
