package ru.itpark.lessons.storage.prices.presentation

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.itpark.lessons.storage.generated.jooq.prices.prices.tables.pojos.Prices
import ru.itpark.lessons.storage.prices.repository.PricesRepository
import java.util.*

@RestController
@RequestMapping("/")
class TestController(
    private val pricesRepository: PricesRepository,
) {
    @PostMapping
    fun test(
        @RequestBody prices: Prices,
    ) {
        pricesRepository.customInsert(prices)
    }

    data class FindByParams(
        val goodForeignId: UUID,
        val retailerId: String,
        val warehouseForeignId: String,
    )

    @PostMapping("/find")
    fun test(
        @RequestBody params: FindByParams,
    ) = pricesRepository.findByGoodForeignId(
        retailerId = params.retailerId,
        goodForeignId = params.goodForeignId,
        warehouseForeignId = params.warehouseForeignId,
    )
}
