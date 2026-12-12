package com.example.catalog.adapter.`in`.web

import com.example.catalog.adapter.`in`.web.api.CurrencyApi
import com.example.catalog.application.domain.service.ExchangeRateProvider
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class CurrencyResponse(
    val code: String,
    val name: String,
)

@RestController
@RequestMapping("/api/v1/currencies")
@Tag(name = "Currencies", description = "Currencies accepted for product prices")
class CurrencyController(
    private val exchangeRates: ExchangeRateProvider,
): CurrencyApi {
    override fun findAll(): List<CurrencyResponse> =
        exchangeRates
            .supportedCurrencies()
            .map { (code, name) -> CurrencyResponse(code, name) }
            .sortedBy { it.code }
}
