package com.example.catalog.application.domain.service

import com.example.catalog.common.exception.ExchangeRateUnavailableException
import com.example.catalog.common.exception.UnsupportedCurrencyException
import com.example.catalog.config.ExchangeRateProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.body
import java.math.BigDecimal
import java.time.LocalDate

/** Uses the keyless [Frankfurter API](https://frankfurter.dev), which publishes ECB reference rates. */
@Component
@ConditionalOnProperty(name = ["catalog.exchange.provider"], havingValue = "frankfurter", matchIfMissing = true)
class FrankfurterExchangeRateProvider(
    restClientBuilder: RestClient.Builder,
    properties: ExchangeRateProperties,
) : ExchangeRateProvider {
    private val restClient = restClientBuilder.baseUrl(properties.frankfurter.baseUrl).build()

    override fun latestEuroRate(currency: String): ExchangeRate {
        val response =
            fetch {
                restClient
                    .get()
                    .uri("/latest?base={base}&symbols={currency}", EUR, currency)
                    .retrieve()
                    .onStatus({ it.isSameCodeAs(HttpStatus.NOT_FOUND) }) { _, _ ->
                        throw UnsupportedCurrencyException(currency)
                    }.body<LatestRatesResponse>()
            }
        val rate = response.rates[currency] ?: throw UnsupportedCurrencyException(currency)
        return ExchangeRate(currency = currency, unitsPerEuro = rate, date = response.date)
    }

    override fun supportedCurrencies(): Map<String, String> =
        fetch {
            restClient
                .get()
                .uri("/currencies")
                .retrieve()
                .body<Map<String, String>>()
        }

    private fun <T : Any> fetch(request: () -> T?): T =
        try {
            request() ?: throw ExchangeRateUnavailableException("Frankfurter returned an empty response")
        } catch (ex: RestClientException) {
            throw ExchangeRateUnavailableException("Frankfurter request failed", ex)
        }

    private data class LatestRatesResponse(
        val date: LocalDate,
        val rates: Map<String, BigDecimal>,
    )
}
