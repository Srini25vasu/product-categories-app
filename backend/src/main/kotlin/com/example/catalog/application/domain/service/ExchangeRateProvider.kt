package com.example.catalog.application.domain.service

import java.math.BigDecimal
import java.time.LocalDate

const val EUR = "EUR"

/** Source of euro exchange rates. Implementations wrap a specific external API. */
interface ExchangeRateProvider {
    /**
     * Returns the latest rate for [currency] as units of that currency per one euro.
     *
     * @throws UnsupportedCurrencyException if the provider does not know the currency
     * @throws ExchangeRateUnavailableException if the provider cannot be reached or fails
     */
    fun latestEuroRate(currency: String): ExchangeRate

    /** ISO 4217 currency codes supported by the provider, mapped to their display names. */
    fun supportedCurrencies(): Map<String, String>
}
data class ExchangeRate(
    val currency: String,
    val unitsPerEuro: BigDecimal,
    val date: LocalDate,
)


