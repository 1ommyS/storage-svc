package ru.itpark.lessons.storage.catalog.config.database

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
class CatalogDatabaseConfiguration {
    @Bean
    @ConfigurationProperties("spring.datasource.catalog")
    fun catalogDatasourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    @ConfigurationProperties("spring.datasource.catalog.hikari")
    fun catalogDataSource(): DataSource = catalogDatasourceProperties().initializeDataSourceBuilder().build()

    @Bean("catalogTransactionManager")
    fun catalogTransactionManager(catalogDataSource: DataSource) = DataSourceTransactionManager(catalogDataSource)

    @Bean("catalogConnectionProvider")
    fun catalogConnectionProvider(catalogDataSource: DataSource): ConnectionProvider =
        DataSourceConnectionProvider(TransactionAwareDataSourceProxy(catalogDataSource))

    @Bean("catalogTransactionProvider")
    fun catalogTransactionProvider(catalogTransactionManager: DataSourceTransactionManager) =
        SpringTransactionProvider(catalogTransactionManager)

    @Bean("catalogTransactionTemplate")
    fun catalogTransactionTemplate(catalogTransactionManager: DataSourceTransactionManager) = TransactionTemplate(catalogTransactionManager)

    @Bean
    fun catalogDbConfiguration(
        catalogConnectionProvider: ConnectionProvider,
        catalogTransactionProvider: TransactionProvider,
    ): ConfigurationJooq {
        val config =
            DefaultConfiguration()
                .derive(catalogConnectionProvider)
                .derive(catalogTransactionProvider)
                .derive(SQLDialect.POSTGRES)

        config.settings().isReturnRecordToPojo = false
        config.settings().isReturnAllOnUpdatableRecord = false
//        config.settings().batchSize = 100
        return config
    }

    @Bean("catalogDslContext")
    fun catalogDslContext(catalogDbConfiguration: ConfigurationJooq) = DefaultDSLContext(catalogDbConfiguration)
}
