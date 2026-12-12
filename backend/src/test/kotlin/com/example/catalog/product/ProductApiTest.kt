package com.example.catalog.product

import com.example.catalog.application.domain.service.ExchangeRate
import com.example.catalog.application.domain.service.ExchangeRateProvider
import com.example.catalog.common.exception.ExchangeRateUnavailableException
import com.example.catalog.common.exception.UnsupportedCurrencyException
import com.example.catalog.createAndGetId
import com.example.catalog.createCategory
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductApiTest(
    @Autowired private val mockMvc: MockMvc,
) {
    @MockkBean
    private lateinit var exchangeRates: ExchangeRateProvider

    private val rateDate = LocalDate.of(2026, 12, 4)

    @Test
    fun `creates a product priced in a foreign currency and stores the euro conversion`() {
        every { exchangeRates.latestEuroRate("USD") } returns ExchangeRate("USD", BigDecimal("1.0801"), rateDate)
        val laptops = mockMvc.createCategory("Laptops")

        mockMvc
            .post("/api/v1/products") {
                contentType = MediaType.APPLICATION_JSON
                content = productJson(categoryId = laptops, amount = "1299.00", currency = "usd")
            }.andExpect {
                status { isCreated() }
                jsonPath("$.name") { value("MacBook Air") }
                jsonPath("$.categoryId") { value(laptops) }
                jsonPath("$.price.amount") { value(1299.0) }
                jsonPath("$.price.currency") { value("USD") }
                jsonPath("$.priceEur") { value(1202.67) }
                jsonPath("$.exchangeRate") { value(1.0801) }
                jsonPath("$.exchangeRateDate") { value("2026-12-04") }
            }
    }

    @Test
    fun `rejects unsupported currencies`() {
        every { exchangeRates.latestEuroRate("XYZ") } throws UnsupportedCurrencyException("XYZ")
        val laptops = mockMvc.createCategory("Laptops")

        mockMvc
            .post("/api/v1/products") {
                contentType = MediaType.APPLICATION_JSON
                content = productJson(categoryId = laptops, currency = "XYZ")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.detail") { value("Currency 'XYZ' is not supported") }
            }
    }

    @Test
    fun `reports an unavailable exchange rate provider`() {
        every { exchangeRates.latestEuroRate("USD") } throws ExchangeRateUnavailableException("down")
        val laptops = mockMvc.createCategory("Laptops")

        mockMvc
            .post("/api/v1/products") {
                contentType = MediaType.APPLICATION_JSON
                content = productJson(categoryId = laptops, currency = "USD")
            }.andExpect { status { isServiceUnavailable() } }
    }

    @Test
    fun `validates the request`() {
        mockMvc
            .post("/api/v1/products") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"","categoryId":1,"price":{"amount":-1,"currency":"EURO"}}"""
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.errors.name") { exists() }
                jsonPath("$['errors']['price.amount']") { exists() }
                jsonPath("$['errors']['price.currency']") { value("must be a 3-letter ISO 4217 code") }
            }
    }

    @Test
    fun `lists products of a category including its subcategories`() {
        val electronics = mockMvc.createCategory("Electronics")
        val phones = mockMvc.createCategory("Phones", electronics)
        val books = mockMvc.createCategory("Books")
        createProduct("Tablet", electronics)
        createProduct("Phone", phones)
        createProduct("Novel", books)

        mockMvc.get("/api/v1/products?categoryId=$electronics").andExpect {
            status { isOk() }
            jsonPath("$[*].name") { value(contains("Phone", "Tablet")) }
        }
        mockMvc.get("/api/v1/products?categoryId=$electronics&includeSubcategories=false").andExpect {
            jsonPath("$[*].name") { value(contains("Tablet")) }
        }
        mockMvc.get("/api/v1/products?categoryId=999999").andExpect { status { isNotFound() } }
    }

    @Test
    fun `keeps the stored conversion when the price is unchanged`() {
        every { exchangeRates.latestEuroRate("USD") } returns ExchangeRate("USD", BigDecimal("1.0801"), rateDate)
        val laptops = mockMvc.createCategory("Laptops")
        val accessories = mockMvc.createCategory("Accessories")
        val id = createProduct("Dock", laptops, amount = "100", currency = "USD")

        mockMvc
            .put("/api/v1/products/$id") {
                contentType = MediaType.APPLICATION_JSON
                content =
                    productJson(name = "USB-C Dock", categoryId = accessories, amount = "100.00", currency = "USD")
            }.andExpect {
                status { isOk() }
                jsonPath("$.name") { value("USB-C Dock") }
                jsonPath("$.categoryId") { value(accessories) }
                jsonPath("$.priceEur") { value(92.58) }
            }
        verify(exactly = 1) { exchangeRates.latestEuroRate("USD") }
    }

    @Test
    fun `recalculates the euro price when the price changes`() {
        val laptops = mockMvc.createCategory("Laptops")
        val id = createProduct("Laptop", laptops, amount = "1000", currency = "EUR")
        every { exchangeRates.latestEuroRate("GBP") } returns ExchangeRate("GBP", BigDecimal("0.8"), rateDate)

        mockMvc
            .put("/api/v1/products/$id") {
                contentType = MediaType.APPLICATION_JSON
                content = productJson(categoryId = laptops, amount = "800", currency = "GBP")
            }.andExpect {
                status { isOk() }
                jsonPath("$.price.currency") { value("GBP") }
                jsonPath("$.priceEur") { value(1000.0) }
            }
    }

    @Test
    fun `deletes a product`() {
        val laptops = mockMvc.createCategory("Laptops")
        val id = createProduct("Laptop", laptops)

        mockMvc.delete("/api/v1/products/$id").andExpect { status { isNoContent() } }
        mockMvc.get("/api/v1/products/$id").andExpect {
            status { isNotFound() }
            jsonPath("$.detail") { value("Product $id not found") }
        }
    }

    private fun createProduct(
        name: String,
        categoryId: Long,
        amount: String = "10",
        currency: String = "EUR",
    ): Long = mockMvc.createAndGetId("/api/v1/products", productJson(name, categoryId, amount, currency))

    private fun productJson(
        name: String = "MacBook Air",
        categoryId: Long,
        amount: String = "10",
        currency: String = "EUR",
    ) =
        """{"name":"$name","description":"desc","categoryId":$categoryId,"price":{"amount":$amount,"currency":"$currency"}}"""
}
