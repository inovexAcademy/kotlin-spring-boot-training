package de.inovex.weblayer.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.config.EnableWebFlux
import org.springframework.web.reactive.config.WebFluxConfigurer

/**
 * WebFlux configuration.
 * 
 * Demonstrates:
 * - Enabling WebFlux reactive web support
 * - Custom configuration options available through WebFluxConfigurer
 */
@Configuration
@EnableWebFlux
class WebConfiguration : WebFluxConfigurer

