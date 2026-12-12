package com.example.catalog.exchange

import com.example.catalog.application.domain.service.ExchangeRate
import com.example.catalog.application.domain.service.FrankfurterExchangeRateProvider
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

class FrankfurterExchangeRateProviderTest {
    private val restClientBuilder = RestClient.builder()
    private val server = MockRestServiceServer.bindTo(restClientBuilder).build()
    private val provider =
        FrankfurterExchangeRateProvider(
            restClientBuilder,
            ExchangeRateProperties(frankfurter = ExchangeRateProperties.Frankfurter(baseUrl = BASE_URL)),
        )

    @Test
    fun `returns the latest euro rate`() {
        server
            .expect(requestTo("$BASE_URL/latest?base=EUR&symbols=USD"))
            .andRespond(
                withSuccess(
                    """{"amount":1.0,"base":"EUR","date":"2026-12-04","rates":{"USD":1.0801}}""",
                    MediaType.APPLICATION_JSON,
                ),
            )

        val rate = provider.latestEuroRate("USD")

        assertEquals(ExchangeRate("USD", BigDecimal("1.0801"), LocalDate.of(2026, 12, 4)), rate)
        server.verify()
    }

    @Test
    fun `unknown currencies are reported as unsupported`() {
        server
            .expect(requestTo("$BASE_URL/latest?base=EUR&symbols=XYZ"))
            .andRespond(withStatus(HttpStatus.NOT_FOUND).body("""{"message":"not found"}"""))

        assertThrows<UnsupportedCurrencyException> { provider.latestEuroRate("XYZ") }
    }

    @Test
    fun `server errors are reported as unavailable`() {
        server
            .expect(requestTo("$BASE_URL/latest?base=EUR&symbols=USD"))
            .andRespond(withStatus(HttpStatus.BAD_GATEWAY))

        assertThrows<ExchangeRateUnavailableException> { provider.latestEuroRate("USD") }
    }

    @Test
    fun `lists supported currencies`() {
        server
            .expect(requestTo("$BASE_URL/currencies"))
            .andRespond(withSuccess("""{"EUR":"Euro","USD":"United States Dollar"}""", MediaType.APPLICATION_JSON))

        assertEquals(mapOf("EUR" to "Euro", "USD" to "United States Dollar"), provider.supportedCurrencies())
    }

    private companion object {
        const val BASE_URL = "https://frankfurter.test/v1"
    }
}
