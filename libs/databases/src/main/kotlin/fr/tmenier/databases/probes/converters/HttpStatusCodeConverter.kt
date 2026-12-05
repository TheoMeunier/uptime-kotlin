package fr.tmenier.databases.probes.converters

import fr.tmenier.databases.probes.model.HttpStatusCode
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Convert

@Convert
class HttpStatusCodeConverter : AttributeConverter<List<HttpStatusCode>, String> {
    override fun convertToDatabaseColumn(attribute: List<HttpStatusCode>?): String? =
        attribute
            ?.joinToString(",") { it.value }

    override fun convertToEntityAttribute(dbData: String?): List<HttpStatusCode>? =
        dbData
            ?.split(",")
            ?.mapNotNull { raw ->
                val normalized = raw.trim().replace("–", "-")
                HttpStatusCode.entries.firstOrNull { it.value == normalized }
            }
}
