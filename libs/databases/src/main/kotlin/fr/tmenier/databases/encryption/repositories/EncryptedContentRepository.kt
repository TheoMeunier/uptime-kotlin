package fr.tmenier.databases.encryption.repositories

import com.fasterxml.jackson.databind.JsonNode
import fr.tmenier.databases.encryption.dtos.EncryptedContentRow
import fr.tmenier.databases.encryption.model.EncryptedContentTable
import fr.tmenier.databases.probes.model.ProbeProtocol
import jakarta.enterprise.context.ApplicationScoped
import jakarta.persistence.EntityManager
import java.util.UUID

@ApplicationScoped
class EncryptedContentRepository(
    private val em: EntityManager,
) {
    fun findWithEncryptedValues(table: EncryptedContentTable): List<EncryptedContentRow> =
        em
            .createNativeQuery(
                "SELECT id, CAST(content AS text) FROM ${table.tableName} " +
                    "WHERE CAST(content AS text) LIKE :marker ORDER BY id",
            ).setParameter("marker", "%\"enc:v_:%")
            .resultList
            .map { row ->
                row as Array<*>
                EncryptedContentRow(id = row[0] as UUID, content = row[1] as String)
            }

    fun findProbeContents(protocol: ProbeProtocol): List<Pair<UUID, JsonNode>> =
        em
            .createQuery(
                "SELECT p.id, p.content FROM ProbeEntity p WHERE p.protocol = :protocol AND p.content IS NOT NULL ORDER BY p.id",
                Array<Any?>::class.java,
            ).setParameter("protocol", protocol)
            .resultList
            .map { row -> row[0] as UUID to row[1] as JsonNode }

    fun replaceContent(
        table: EncryptedContentTable,
        id: UUID,
        previous: String,
        next: String,
    ): Boolean =
        em
            .createNativeQuery(
                "UPDATE ${table.tableName} SET content = CAST(:next AS jsonb) " +
                    "WHERE id = :id AND content = CAST(:previous AS jsonb)",
            ).setParameter("next", next)
            .setParameter("id", id)
            .setParameter("previous", previous)
            .executeUpdate() == 1
}
