package com.example.catalog.adapter.inbound.web.dto

import com.example.catalog.application.domain.model.Product
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate

@Schema(description = "An amount of money in a given currency")
data class Money(
    @field:PositiveOrZero
    @field:Digits(integer = 15, fraction = 4)
    @field:Schema(example = "1299.00")
    val amount: BigDecimal,
    @field:Pattern(regexp = "[A-Za-z]{3}", message = "must be a 3-letter ISO 4217 code")
    @field:Schema(description = "ISO 4217 currency code", example = "USD")
    val currency: String,
)

@Schema(description = "Data to create or update a product")
data class ProductRequest(
    @field:NotBlank
    @field:Size(max = 200)
    @field:Schema(example = "MacBook Air 13")
    val name: String,
    @field:Size(max = 2000)
    val description: String? = null,
    @field:Schema(example = "3")
    val categoryId: Long,
    @field:Valid
    @field:Schema(description = "Price in any supported currency; converted to EUR on save")
    val price: Money,
)

@Schema(description = "A product with its original price and its euro equivalent")
data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val categoryId: Long,
    @field:Schema(description = "Price as entered")
    val price: Money,
    @field:Schema(description = "Price converted to EUR", example = "1202.67")
    val priceEur: BigDecimal,
    @field:Schema(description = "Units of the original currency per one euro used for the conversion")
    val exchangeRate: BigDecimal,
    @field:Schema(description = "Date of the exchange rate used for the conversion")
    val exchangeRateDate: LocalDate,
)

fun Product.toResponse() =
    ProductResponse(
        id = checkNotNull(id),
        name = name,
        description = description,
        categoryId = checkNotNull(category.id),
        price = Money(price.amount, price.currency),
        priceEur = price.amountEur,
        exchangeRate = price.exchangeRate,
        exchangeRateDate = price.rateDate,
    )
