package com.example.catalog.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("catalog.exchange")
data class ExchangeRateProperties(
    /** Which [com.example.catalog.application.domain.service.ExchangeRateProvider] to use: `frankfurter` or `fixer`. */
    val provider: String = "frankfurter",
    val frankfurter: Frankfurter = Frankfurter(),
    val fixer: Fixer = Fixer(),
) {
    data class Frankfurter(
        val baseUrl: String = "https://api.frankfurter.dev/v1",
    )

    data class Fixer(
        val baseUrl: String = "http://data.fixer.io/api",
        val apiKey: String = "",
    )
}
