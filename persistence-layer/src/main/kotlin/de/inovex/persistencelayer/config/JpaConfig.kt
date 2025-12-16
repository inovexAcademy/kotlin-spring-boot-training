package de.inovex.persistencelayer.config

import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

/**
 * JPA configuration for the persistence layer.
 * Enables JPA repositories and entity scanning.
 */
@Configuration
@EnableJpaRepositories(basePackages = ["de.inovex.persistencelayer.task.repository"])
@EntityScan(basePackages = ["de.inovex.persistencelayer.task.repository"])
class JpaConfig

