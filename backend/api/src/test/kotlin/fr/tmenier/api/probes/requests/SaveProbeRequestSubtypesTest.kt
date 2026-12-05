package fr.tmenier.api.probes.requests

import com.fasterxml.jackson.annotation.JsonSubTypes
import fr.tmenier.databases.probes.model.ProbeProtocol
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SaveProbeRequestSubtypesTest {
    private val subtypes = BaseSaveProbeRequest::class.java.getAnnotation(JsonSubTypes::class.java).value

    @Test
    fun `every protocol has a request type`() {
        assertEquals(ProbeProtocol.entries.map { it.value }.sorted(), subtypes.map { it.name }.sorted())
    }

    @Test
    fun `every request class is registered once`() {
        val registered = subtypes.map { it.value }

        assertEquals(registered.size, registered.toSet().size, "a request class is registered twice")
        assertEquals(BaseSaveProbeRequest::class.sealedSubclasses.toSet(), registered.toSet())
    }
}
