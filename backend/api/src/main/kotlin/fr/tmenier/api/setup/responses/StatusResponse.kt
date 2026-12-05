package fr.tmenier.api.setup.responses

import com.fasterxml.jackson.annotation.JsonInclude
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@JsonInclude(JsonInclude.Include.NON_NULL)
data class StatusResponse(
    val status: String,
    val demo: DemoCredentials? = null,
)
