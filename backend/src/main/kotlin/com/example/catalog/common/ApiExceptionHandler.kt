package com.example.catalog.common

import com.example.catalog.exchange.exception.ExchangeRateUnavailableException
import com.example.catalog.exchange.exception.UnsupportedCurrencyException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Translates domain and validation exceptions into a unified error response.
 */
@RestControllerAdvice
class ApiExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException): ResponseEntity<ErrorResponse> =
        errorResponse(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException): ResponseEntity<ErrorResponse> =
        errorResponse(HttpStatus.CONFLICT, ex.message)

    @ExceptionHandler(UnsupportedCurrencyException::class)
    fun handleUnsupportedCurrency(ex: UnsupportedCurrencyException): ResponseEntity<ErrorResponse> =
        errorResponse(HttpStatus.BAD_REQUEST, ex.message)

    @ExceptionHandler(ExchangeRateUnavailableException::class)
    fun handleExchangeRateUnavailable(ex: ExchangeRateUnavailableException): ResponseEntity<ErrorResponse> {
        log.warn("Exchange rate lookup failed", ex)
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.message)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.BAD_REQUEST
        val errors =
            ex.bindingResult.fieldErrors.associate { fieldError ->
                fieldError.field to (fieldError.defaultMessage ?: "is invalid")
            }
        return errorResponse(status, "Request validation failed", errors)
    }

    private fun errorResponse(
        status: HttpStatus,
        message: String?,
        errors: Map<String, String> = emptyMap(),
    ): ResponseEntity<ErrorResponse> {
        val body =
            ErrorResponse(
                status = status.value(),
                error = status.reasonPhrase,
                message = message ?: status.reasonPhrase,
                errors = errors.ifEmpty { null },
            )
        return ResponseEntity.status(status).body(body)
    }
}
