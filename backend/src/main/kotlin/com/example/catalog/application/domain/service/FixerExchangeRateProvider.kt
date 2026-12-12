package com.example.catalog.application.domain.service

import com.example.catalog.common.exception.ExchangeRateUnavailableException
import com.example.catalog.common.exception.UnsupportedCurrencyException
import com.example.catalog.config.ExchangeRateProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.HttpStatusCode
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.body
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Uses the [Fixer API](https://fixer.io). The free plan always quotes rates against EUR,
 * which is exactly what we need, so no `base` parameter is sent.
 *
 * Fixer reports failures in the body (`success: false`), sometimes with an HTTP error status,
 * so error statuses are not treated as exceptions and the body is always inspected.
 */
@Component
@ConditionalOnProperty(name = ["catalog.exchange.provider"], havingValue = "fixer")
class FixerExchangeRateProvider(
    restClientBuilder: RestClient.Builder,
    properties: ExchangeRateProperties,
) : ExchangeRateProvider {
    private val apiKey = properties.fixer.apiKey
    private val restClient = restClientBuilder.baseUrl(properties.fixer.baseUrl).build()

    init {
        require(apiKey.isNotBlank()) { "catalog.exchange.fixer.api-key (FIXER_API_KEY) must be set to use Fixer" }
    }

    override fun latestEuroRate(currency: String): ExchangeRate {
        val response = fetch("/latest?access_key={key}&symbols={currency}", currency)
        if (response.error?.code == INVALID_CURRENCY_CODES) throw UnsupportedCurrencyException(currency)

        val successful = response.requireSuccess()
        val rate = successful.rates?.get(currency) ?: throw UnsupportedCurrencyException(currency)
        val date = successful.date ?: throw ExchangeRateUnavailableException("Fixer response has no date")
        return ExchangeRate(currency = currency, unitsPerEuro = rate, date = date)
    }

    override fun supportedCurrencies(): Map<String, String> =
        fetch("/symbols?access_key={key}").requireSuccess().symbols
            ?: throw ExchangeRateUnavailableException("Fixer response has no symbols")

    private fun fetch(
        uri: String,
        vararg uriVariables: Any,
    ): FixerResponse =
        try {
            restClient
                .get()
                .uri(uri, apiKey, *uriVariables)
                .retrieve()
                .onStatus(HttpStatusCode::isError) { _, _ -> } // inspected via the body instead
                .body<FixerResponse>()
                ?: throw ExchangeRateUnavailableException("Fixer returned an empty response")
        } catch (ex: RestClientException) {
            throw ExchangeRateUnavailableException("Fixer request failed", ex)
        }

    private fun FixerResponse.requireSuccess(): FixerResponse {
        if (!success) {
            throw ExchangeRateUnavailableException("Fixer error ${error?.code} (${error?.type}): ${error?.info}")
        }
        return this
    }

    private data class FixerResponse(
        val success: Boolean,
        val date: LocalDate? = null,
        val rates: Map<String, BigDecimal>? = null,
        val symbols: Map<String, String>? = null,
        val error: FixerError? = null,
    )

    private data class FixerError(
        val code: Int,
        val type: String? = null,
        val info: String? = null,
    )

    private companion object {
        /** Fixer's error code for unknown currency symbols. */
        const val INVALID_CURRENCY_CODES = 202
    }
}
