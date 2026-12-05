package fr.tmenier.databases.encryption.dtos

import io.quarkus.runtime.annotations.RegisterForReflection
import java.util.UUID

@RegisterForReflection
data class EncryptedContentRow(
    val id: UUID,
    val content: String,
)
