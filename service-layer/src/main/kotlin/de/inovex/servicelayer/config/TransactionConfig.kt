package de.inovex.servicelayer.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.transaction.PlatformTransactionManager
import javax.sql.DataSource

/**
 * Transaction configuration.
 * Provides a transaction manager for @Transactional support.
 * Uses an in-memory H2 datasource for demonstration purposes.
 */
@Configuration
class TransactionConfig {

    @Bean
    fun transactionManager(dataSource: DataSource): PlatformTransactionManager {
        return DataSourceTransactionManager(dataSource)
    }
}

