package ru.itpark.lessons.storage.prices.repository.partitions

import org.jooq.DSLContext
import org.jooq.Table
import org.jooq.impl.DSL
import org.jooq.impl.DSL.count
import org.jooq.impl.TableImpl
import org.springframework.stereotype.Component
import ru.itpark.lessons.storage.generated.jooq.prices.information_schema.tables.references.TABLES
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.Prices.Companion.PRICES_
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.records.PricesRecord

@Component
class PricesPartitioner(
    private val pricesDslContext: DSLContext,
) {
    companion object {
        private const val FILL_FACTOR = 50

        private const val CREATE_PARTITION_QUERY =
            "CREATE TABLE IF NOT EXISTS :partitionRel PARTITION OF :parentRel FOR VALUES IN (:partitionKey) WITH (fillfactor = $FILL_FACTOR)"

        fun createPartitionKey(
            retailerId: String,
            warehouseForeignId: String,
        ) = "${retailerId}_$warehouseForeignId".lowercase()

        fun createPartitionTableName(partitionKey: String) = "${PRICES_.name}_$partitionKey".lowercase()
    }

    fun createPartitionIfNotExists(
        parentTable: Table<PricesRecord>,
        partitionKey: String,
    ): TableImpl<PricesRecord> {
        val partitionSchema = parentTable.schema?.name!!
        val pTableName = createPartitionTableName(partitionKey)

        val table = fetchTable(partitionSchema, pTableName)

        if (table != null) return table

        return createPartition(
            tableName = parentTable.name,
            partitionSchema = partitionSchema,
            partitionTable = pTableName,
            partitionKey = partitionKey,
        )
    }

    private fun createPartition(
        tableName: String,
        partitionSchema: String,
        partitionTable: String,
        partitionKey: String,
    ): TableImpl<PricesRecord> {
        pricesDslContext.transaction { tx ->
            val query =
                tx.dsl().query(
                    CREATE_PARTITION_QUERY,
                    DSL.unquotedName("$partitionSchema.\"$partitionTable\""),
                    DSL.unquotedName("$partitionSchema.$tableName"),
                    DSL.value(partitionKey),
                )

            query.execute()
        }

        return TableImpl(DSL.name(partitionTable), DSL.schema(partitionSchema))
    }

    fun fetchTable(
        pSchema: String,
        tableName: String,
    ): TableImpl<PricesRecord>? {
        val count =
            pricesDslContext
                .select(count())
                .from(TABLES)
                .where(TABLES.TABLE_SCHEMA.eq(pSchema))
                .and(TABLES.TABLE_NAME.eq(tableName))
                .fetchOne(0, Int::class.java) ?: 0

        return if (count > 0) {
            TableImpl(DSL.name(tableName), DSL.schema(pSchema))
        } else {
            null
        }
    }
}
