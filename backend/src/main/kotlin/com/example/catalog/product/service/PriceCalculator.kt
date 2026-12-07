package com.example.catalog.product.service

import com.example.catalog.exchange.EUR
import com.example.catalog.exchange.ExchangeRateProvider
import com.example.catalog.product.entities.Price
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.time.LocalDate

/** Converts an entered amount into a [com.example.catalog.product.entities.Price] with its euro equivalent. */
@Component
class PriceCalculator(
  private val exchangeRates: ExchangeRateProvider,
  private val clock: Clock,
) {
    fun calculate(
      amount: BigDecimal,
      currency: String,
    ): Price {
        val code = currency.uppercase()
        if (code == EUR) {
            return Price(amount, EUR, amount.toEuroScale(), BigDecimal.ONE, LocalDate.now(clock))
        }

        val rate = exchangeRates.latestEuroRate(code)
        val amountEur = amount.divide(rate.unitsPerEuro, EUR_SCALE, RoundingMode.HALF_EVEN)
        return Price(amount, code, amountEur, rate.unitsPerEuro, rate.date)
    }

    private fun BigDecimal.toEuroScale() = setScale(EUR_SCALE, RoundingMode.HALF_EVEN)

    private companion object {
        const val EUR_SCALE = 2
    }
}
