package com.example.catalog.product

import com.example.catalog.application.domain.service.ExchangeRate
import com.example.catalog.application.domain.service.ExchangeRateProvider
import com.example.catalog.application.domain.service.PriceCalculator
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.assertEquals

class PriceCalculatorTest {
    private val today = LocalDate.of(2026, 12, 6)
    private val clock = Clock.fixed(today.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val exchangeRates = mockk<ExchangeRateProvider>()
    private val calculator = PriceCalculator(exchangeRates, clock)

    @Test
    fun `euro prices are taken as-is without calling the provider`() {
        val price = calculator.calculate(BigDecimal("19.9"), "eur")

        assertEquals("EUR", price.currency)
        assertEquals(BigDecimal("19.90"), price.amountEur)
        assertEquals(BigDecimal.ONE, price.exchangeRate)
        assertEquals(today, price.rateDate)
        verify(exactly = 0) { exchangeRates.latestEuroRate(any()) }
    }

    @Test
    fun `foreign prices are divided by the euro rate and rounded half-even to cents`() {
        val rateDate = LocalDate.of(2026, 12, 4)
        every { exchangeRates.latestEuroRate("USD") } returns ExchangeRate("USD", BigDecimal("1.0801"), rateDate)

        val price = calculator.calculate(BigDecimal("1299.00"), "usd")

        assertEquals(BigDecimal("1299.00"), price.amount)
        assertEquals("USD", price.currency)
        assertEquals(BigDecimal("1202.67"), price.amountEur)
        assertEquals(BigDecimal("1.0801"), price.exchangeRate)
        assertEquals(rateDate, price.rateDate)
    }
}
