package de.inovex.persistencelayer.config

import de.inovex.persistencelayer.config.converter.TaskPriorityReadConverter
import de.inovex.persistencelayer.config.converter.TaskPriorityWriteConverter
import de.inovex.persistencelayer.config.converter.TaskStatusReadConverter
import de.inovex.persistencelayer.config.converter.TaskStatusWriteConverter
import io.r2dbc.spi.ConnectionFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator
import org.springframework.core.io.ClassPathResource

/**
 * R2DBC Database Configuration.
 * 
 * EXERCISE 3.1e: Register Converters
 * 
 * After implementing the converters in EnumConverters.kt,
 * they need to be registered here so R2DBC knows to use them.
 * 
 * Study how converters are added to the list in getCustomConverters().
 */
@Configuration
@EnableR2dbcRepositories
class DatabaseConfiguration(
    private val connectionFactory: ConnectionFactory
) : AbstractR2dbcConfiguration() {

    override fun connectionFactory(): ConnectionFactory = connectionFactory

    /**
     * TODO: After implementing Exercise 3.1a-d, uncomment the converters below
     * to register them with R2DBC.
     * 
     * Once registered, you can change TaskEntity to use enum types directly
     * instead of Strings!
     */
    override fun getCustomConverters(): List<Any> {
        return listOf(
            // TODO: Uncomment after implementing Exercise 3.1a-d
            // TaskPriorityWriteConverter(),
            // TaskPriorityReadConverter(),
            // TaskStatusWriteConverter(),
            // TaskStatusReadConverter()
        )
    }

    /**
     * Initialize database with schema.sql on startup.
     */
    @Bean
    fun initializer(connectionFactory: ConnectionFactory): ConnectionFactoryInitializer {
        val initializer = ConnectionFactoryInitializer()
        initializer.setConnectionFactory(connectionFactory)
        initializer.setDatabasePopulator(
            ResourceDatabasePopulator(ClassPathResource("schema.sql"))
        )
        return initializer
    }
}
