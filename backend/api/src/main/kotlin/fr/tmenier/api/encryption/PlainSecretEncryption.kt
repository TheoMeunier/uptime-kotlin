package fr.tmenier.api.encryption

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ArrayNode
import com.fasterxml.jackson.databind.node.ObjectNode
import fr.tmenier.databases.encryption.model.EncryptedContentTable
import fr.tmenier.databases.encryption.repositories.EncryptedContentRepository
import fr.tmenier.databases.probes.model.ProbeProtocol
import fr.tmenier.platform.crypto.EncryptionService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class PlainSecretEncryption(
    private val encryptionService: EncryptionService,
    private val contentRepository: EncryptedContentRepository,
    private val objectMapper: ObjectMapper,
) {
    fun encryptAll(): Int {
        var encrypted = 0
        contentRepository.findProbeContents(ProbeProtocol.HTTP).forEach { (id, stored) ->
            val document = stored.deepCopy<JsonNode>() as? ObjectNode ?: return@forEach
            val changed = encryptHttpCredentials(document)
            if (changed > 0 &&
                contentRepository.replaceContent(
                    EncryptedContentTable.PROBES,
                    id,
                    objectMapper.writeValueAsString(stored),
                    objectMapper.writeValueAsString(document),
                )
            ) {
                encrypted += changed
            }
        }
        return encrypted
    }

    private fun encryptHttpCredentials(document: ObjectNode): Int {
        var changed = encryptRequestCredentials(document)
        (document.get("steps") as? ArrayNode)?.forEach { step ->
            (step as? ObjectNode)?.let { changed += encryptRequestCredentials(it) }
        }
        return changed
    }

    private fun encryptRequestCredentials(request: ObjectNode): Int {
        var changed = 0
        (request.get("headers") as? ObjectNode)?.let { headers ->
            headers
                .fieldNames()
                .asSequence()
                .toList()
                .forEach { changed += encryptField(headers, it) }
        }
        (request.get("authentication") as? ObjectNode)?.let { authentication ->
            changed += encryptField(authentication, "password") + encryptField(authentication, "token")
        }
        return changed
    }

    private fun encryptField(
        node: ObjectNode,
        name: String,
    ): Int {
        val value = node.get(name)?.takeIf(JsonNode::isTextual)?.asText() ?: return 0
        if (value.isEmpty() || encryptionService.hasEncryptionMarker(value)) return 0

        node.put(name, encryptionService.encrypt(value))
        return 1
    }
}
