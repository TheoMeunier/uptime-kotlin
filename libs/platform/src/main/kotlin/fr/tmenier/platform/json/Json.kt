package fr.tmenier.platform.json

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule

object Json {
    val mapper: ObjectMapper =
        ObjectMapper()
            .registerKotlinModule()
            .findAndRegisterModules()
}
