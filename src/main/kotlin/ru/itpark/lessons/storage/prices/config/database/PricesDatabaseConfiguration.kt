package ru.itpark.lessons.storage.prices.config.database

import org.jooq.ConnectionProvider
import org.jooq.SQLDialect
import org.jooq.TransactionProvider
import org.jooq.impl.DataSourceConnectionProvider
import org.jooq.impl.DefaultConfiguration
import org.jooq.impl.DefaultDSLContext
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties
import org.springframework.boot.autoconfigure.jooq.SpringTransactionProvider
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy
import org.springframework.transaction.support.TransactionTemplate
import javax.sql.DataSource
import org.jooq.Configuration as ConfigurationJooq

@Configuration
class PricesDatabaseConfiguration {
    @Bean
    @ConfigurationProperties("spring.datasource.prices")
    fun pricesDatasourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    @ConfigurationProperties("spring.datasource.prices.hikari")
    fun pricesDataSource(): DataSource = pricesDatasourceProperties().initializeDataSourceBuilder().build()

    @Bean("pricesTransactionManager")
    fun pricesTransactionManager(pricesDataSource: DataSource) = DataSourceTransactionManager(pricesDataSource)

    @Bean("pricesConnectionProvider")
    fun pricesConnectionProvider(pricesDataSource: DataSource): ConnectionProvider =
        DataSourceConnectionProvider(TransactionAwareDataSourceProxy(pricesDataSource))

    @Bean("pricesTransactionProvider")
    fun pricesTransactionProvider(pricesTransactionManager: DataSourceTransactionManager) =
        SpringTransactionProvider(pricesTransactionManager)

    @Bean("pricesTransactionTemplate")
    fun pricesTransactionTemplate(pricesTransactionManager: DataSourceTransactionManager) = TransactionTemplate(pricesTransactionManager)

    @Bean("pricesDbConfiguration")
    fun pricesDbConfiguration(
        pricesConnectionProvider: ConnectionProvider,
        pricesTransactionProvider: TransactionProvider,
    ): ConfigurationJooq {
        val config =
            DefaultConfiguration()
                .derive(pricesConnectionProvider)
                .derive(pricesTransactionProvider)
                .derive(SQLDialect.POSTGRES)

        config.settings().isReturnRecordToPojo = false
        config.settings().isReturnAllOnUpdatableRecord = false
        config.settings().batchSize = 100
        return config
    }

    @Bean("pricesDslContext")
    fun pricesDslContext(pricesDbConfiguration: ConfigurationJooq) = DefaultDSLContext(pricesDbConfiguration)
}
