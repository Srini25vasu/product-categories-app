package com.example.catalog.exchange.exception

class UnsupportedCurrencyException(
    currency: String,
) : RuntimeException("Currency '$currency' is not supported")

class ExchangeRateUnavailableException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
