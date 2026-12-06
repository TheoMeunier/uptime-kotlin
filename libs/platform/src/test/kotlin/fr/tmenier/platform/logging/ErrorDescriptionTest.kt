package fr.tmenier.platform.logging

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.ConnectException
import java.nio.channels.ClosedChannelException

class ErrorDescriptionTest {
    @Test
    fun `keeps the exception message when present`() {
        assertEquals("Connection refused", ConnectException("Connection refused").describe())
    }

    @Test
    fun `falls back to the exception type when the message is null`() {
        assertEquals("ConnectException", ConnectException().describe())
    }

    @Test
    fun `falls back to the exception type when the message is blank`() {
        assertEquals("IOException", IOException("  ").describe())
    }

    @Test
    fun `uses the first cause message when the exception has none`() {
        val error = ConnectException().apply { initCause(IOException(null, IOException("No route to host"))) }

        assertEquals("ConnectException (No route to host)", error.describe())
    }

    @Test
    fun `names the cause type when no message exists in the chain`() {
        val error = ConnectException().apply { initCause(ClosedChannelException()) }

        assertEquals("ConnectException (ClosedChannelException)", error.describe())
    }

    @Test
    fun `does not loop on a cyclic cause chain`() {
        val first = IOException()
        val second = IOException(null as String?, first)
        first.initCause(second)

        assertEquals("IOException", first.describe())
    }

    @Test
    fun `adds the root cause hidden behind a generic message`() {
        val error = IllegalStateException("Failed to create new KafkaAdminClient", IOException("No resolvable bootstrap urls"))

        assertEquals(
            "Failed to create new KafkaAdminClient (IOException: No resolvable bootstrap urls)",
            error.describeWithRootCause(),
        )
    }

    @Test
    fun `does not repeat a root cause already in the description`() {
        val error = ConnectException().apply { initCause(IOException("No route to host")) }

        assertEquals("ConnectException (No route to host)", error.describeWithRootCause())
    }

    @Test
    fun `keeps the plain description without cause`() {
        assertEquals("Connection refused", ConnectException("Connection refused").describeWithRootCause())
    }
}
