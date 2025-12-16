package de.inovex.weblayer.config

import de.inovex.weblayer.config.serialization.InstantSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.codec.ServerCodecConfigurer
import org.springframework.http.codec.json.KotlinSerializationJsonDecoder
import org.springframework.http.codec.json.KotlinSerializationJsonEncoder
import org.springframework.web.reactive.config.EnableWebFlux
import org.springframework.web.reactive.config.WebFluxConfigurer

/**
 * WebFlux configuration with Kotlinx Serialization.
 * 
 * Demonstrates:
 * - Configuring WebFlux to use kotlinx-serialization instead of Jackson
 * - Custom serializers for java.time types
 * - SerializersModule for contextual serialization
 */
@Configuration
@EnableWebFlux
class WebConfiguration : WebFluxConfigurer {

    /**
     * Json configuration with custom serializers.
     */
    @Bean
    fun json(): Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(InstantSerializer)
        }
    }

    /**
     * Configure HTTP message codecs to use Kotlinx Serialization.
     */
    override fun configureHttpMessageCodecs(configurer: ServerCodecConfigurer) {
        val json = json()
        configurer.defaultCodecs().kotlinSerializationJsonEncoder(KotlinSerializationJsonEncoder(json))
        configurer.defaultCodecs().kotlinSerializationJsonDecoder(KotlinSerializationJsonDecoder(json))
    }
}
