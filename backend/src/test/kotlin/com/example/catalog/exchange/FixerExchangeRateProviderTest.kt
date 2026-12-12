package com.example.catalog.exchange

import com.example.catalog.application.domain.service.ExchangeRate
import com.example.catalog.application.domain.service.FixerExchangeRateProvider
import com.example.catalog.config.ExchangeRateProperties
import com.example.catalog.common.exception.ExchangeRateUnavailableException
import com.example.catalog.common.exception.UnsupportedCurrencyException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals

class FixerExchangeRateProviderTest {
    private val restClientBuilder = RestClient.builder()
    private val server = MockRestServiceServer.bindTo(restClientBuilder).build()
    private val provider = FixerExchangeRateProvider(restClientBuilder, propertiesWithKey(API_KEY))

    @Test
    fun `returns the latest euro rate`() {
        server
            .expect(requestTo("$BASE_URL/latest?access_key=$API_KEY&symbols=GBP"))
            .andRespond(
                withSuccess(
                    """{"success":true,"timestamp":1765000000,"base":"EUR","date":"2026-12-06","rates":{"GBP":0.83765}}""",
                    MediaType.APPLICATION_JSON,
                ),
            )

        val rate = provider.latestEuroRate("GBP")

        assertEquals(ExchangeRate("GBP", BigDecimal("0.83765"), LocalDate.of(2026, 12, 6)), rate)
        server.verify()
    }

    @Test
    fun `invalid currency codes are reported as unsupported`() {
        server
            .expect(requestTo("$BASE_URL/latest?access_key=$API_KEY&symbols=XYZ"))
            .andRespond(withSuccess(errorBody(202, "invalid_currency_codes"), MediaType.APPLICATION_JSON))

        assertThrows<UnsupportedCurrencyException> { provider.latestEuroRate("XYZ") }
    }

    @Test
    fun `api errors returned with an error status are reported as unavailable`() {
        server
            .expect(requestTo("$BASE_URL/latest?access_key=$API_KEY&symbols=GBP"))
            .andRespond(
                withStatus(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorBody(101, "invalid_access_key")),
            )

        val error = assertThrows<ExchangeRateUnavailableException> { provider.latestEuroRate("GBP") }
        assertEquals("Fixer error 101 (invalid_access_key): details", error.message)
    }

    @Test
    fun `lists supported currencies`() {
        server
            .expect(requestTo("$BASE_URL/symbols?access_key=$API_KEY"))
            .andRespond(
                withSuccess(
                    """{"success":true,"symbols":{"EUR":"Euro","GBP":"British Pound Sterling"}}""",
                    MediaType.APPLICATION_JSON,
                ),
            )

        assertEquals(mapOf("EUR" to "Euro", "GBP" to "British Pound Sterling"), provider.supportedCurrencies())
    }

    @Test
    fun `requires an api key`() {
        assertThrows<IllegalArgumentException> {
            FixerExchangeRateProvider(
                RestClient.builder(),
                propertiesWithKey(" "),
            )
        }
    }

    private fun propertiesWithKey(apiKey: String) =
        ExchangeRateProperties(fixer = ExchangeRateProperties.Fixer(baseUrl = BASE_URL, apiKey = apiKey))

    private fun errorBody(
        code: Int,
        type: String,
    ) = """{"success":false,"error":{"code":$code,"type":"$type","info":"details"}}"""

    private companion object {
        const val BASE_URL = "http://fixer.test/api"
        const val API_KEY = "test-key"
    }
}
