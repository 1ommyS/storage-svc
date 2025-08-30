package ru.itpark.lessons.storage.prices.repository.partitions

import org.jooq.Configuration
import org.jooq.DSLContext
import org.jooq.conf.MappedSchema
import org.jooq.conf.MappedTable
import org.jooq.conf.RenderMapping
import org.jooq.conf.Settings
import org.jooq.impl.DSL
import org.springframework.stereotype.Service
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.references.PRICES_
import ru.itpark.lessons.storage.prices.config.database.PricesDatabaseConfiguration

@Service
class PricesPartitionerService(
    private val dbConfiguration: PricesDatabaseConfiguration,
    private val pricesPartitioner: PricesPartitioner,
    private val pricesDbConfiguration: Configuration,
) {
    fun createPartitionIfNotExists(
        retailerId: String,
        warehouseForeignId: String,
    ) {
        pricesPartitioner.createPartitionIfNotExists(
            parentTable = PRICES_,
            partitionKey =
                PricesPartitioner.createPartitionKey(
                    retailerId = retailerId,
                    warehouseForeignId = warehouseForeignId,
                ),
        )
    }

    fun <T> withPartition(
        retailerId: String,
        warehouseForeignId: String,
        query: (DSLContext) -> T,
    ): T {
        val partitionRelName =
            PricesPartitioner.createPartitionTableName(
                partitionKey =
                    PricesPartitioner.createPartitionKey(
                        retailerId = retailerId,
                        warehouseForeignId = warehouseForeignId,
                    ),
            )

        val settings =
            Settings()
                .withRenderMapping(
                    RenderMapping().withSchemata(
                        MappedSchema()
                            .withInput(PRICES_.schema!!.name)
                            .withTables(
                                MappedTable()
                                    .withInput(PRICES_.name)
                                    .withOutput(partitionRelName),
                            ),
                    ),
                )

        return with(pricesDbConfiguration) {
            query.invoke(
                DSL.using(connectionProvider(), dialect(), settings),
            )
        }
    }
}
