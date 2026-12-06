package fr.tmenier.databases.encryption.dtos

import java.util.UUID

data class EncryptedContentRow(
    val id: UUID,
    val content: String,
)
