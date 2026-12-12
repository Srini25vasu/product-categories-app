package com.example.catalog.adapter.inbound.web.api

import com.example.catalog.adapter.inbound.web.CurrencyResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.web.bind.annotation.GetMapping

interface CurrencyApi {
    @GetMapping
    @Operation(summary = "List the currencies product prices can be given in, sorted by code")
    @ApiResponse(responseCode = "200", description = "Supported currencies")
    @ApiResponse(responseCode = "503", description = "The exchange rate provider is unavailable")
    fun findAll(): List<CurrencyResponse>
}
