package com.example.catalog

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import java.time.Clock

@SpringBootApplication
@ConfigurationPropertiesScan
@OpenAPIDefinition(
    info =
        Info(
            title = "Catalog API",
            version = "v1",
            description =
                "Manage products and their category tree. Prices can be given in any supported currency " +
                    "and are converted to EUR. Errors are returned as RFC 9457 problem details.",
        ),
)
class CatalogApplication {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}

fun main(args: Array<String>) {
    runApplication<CatalogApplication>(*args)
}
