package ru.itpark.lessons.storage.prices.repository

import org.jooq.Configuration
import org.springframework.stereotype.Repository
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.daos.PricesDao
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.pojos.Prices
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.records.PricesRecord
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.references.PRICES_
import ru.itpark.lessons.storage.prices.repository.partitions.PricesPartitionerService
import java.util.*

@Repository
class PricesRepository(
//    @Qualifier("pricesDbConfiguration")
    private val pricesDbConfiguration: Configuration,
    private val partitioner: PricesPartitionerService,
) : PricesDao(pricesDbConfiguration) {
    fun findByGoodForeignId(
        retailerId: String,
        warehouseForeignId: String,
        goodForeignId: UUID,
    ): Prices? =
        partitioner.withPartition(retailerId, warehouseForeignId) {
            ctx()
                .selectFrom(PRICES_)
                .where(PRICES_.GOOD_FOREIGN_ID.eq(goodForeignId))
                .fetchInto(Prices::class.java)
                .firstOrNull()
        }

    fun Prices.toDbRecord(): PricesRecord =
        PricesRecord(
            goodForeignId,
            retailerId,
            warehouseForeignId,
            basePrice,
            discount,
            createdAt,
            updatedAt,
            currency,
            partitionKey,
        )

    fun batchUpsert(prices: List<Prices>) {
        partitioner.withPartition(prices.first().retailerId.toString(), prices.first().warehouseForeignId.toString()) {
            val queries =
                prices.map {
                    ctx()
                        .insertInto(PRICES_)
                        .set(it.toDbRecord())
                        .onConflict(
                            PRICES_.PARTITION_KEY,
                            PRICES_.RETAILER_ID,
                            PRICES_.WAREHOUSE_FOREIGN_ID,
                            PRICES_.GOOD_FOREIGN_ID,
                        ).doUpdate()
                        .set(PRICES_.DISCOUNT, it.discount)
                        .set(PRICES_.BASE_PRICE, it.basePrice)
                        .set(PRICES_.CURRENCY, it.currency)
                }
            ctx().batch(queries).execute()
        }
//        logger.trace("Завершено пакетное upsert категорий")
    }

    fun customInsert(prices: Prices) {
        partitioner.createPartitionIfNotExists(prices.retailerId.toString(), prices.warehouseForeignId.toString())

        partitioner.withPartition(prices.retailerId.toString(), prices.warehouseForeignId.toString()) {
            this.insert(prices)
        }
    }
}
