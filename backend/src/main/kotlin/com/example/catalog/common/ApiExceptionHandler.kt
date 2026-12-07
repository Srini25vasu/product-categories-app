package com.example.catalog.common

import com.example.catalog.exchange.exception.ExchangeRateUnavailableException
import com.example.catalog.exchange.exception.UnsupportedCurrencyException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Translates domain and validation exceptions into RFC 9457 problem details.
 */
@RestControllerAdvice
class ApiExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException): ProblemDetail =
        errorResponse(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException): ProblemDetail =
        errorResponse(HttpStatus.CONFLICT, ex.message)

    @ExceptionHandler(UnsupportedCurrencyException::class)
    fun handleUnsupportedCurrency(ex: UnsupportedCurrencyException): ProblemDetail =
        errorResponse(HttpStatus.BAD_REQUEST, ex.message)

    @ExceptionHandler(ExchangeRateUnavailableException::class)
    fun handleExchangeRateUnavailable(ex: ExchangeRateUnavailableException): ProblemDetail {
        log.warn("Exchange rate lookup failed", ex)
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.message)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolation(ex: DataIntegrityViolationException): ProblemDetail {
        log.warn("Data integrity violation", ex)
        return errorResponse(HttpStatus.CONFLICT, "Request conflicts with current data state")
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(ex: MethodArgumentNotValidException): ProblemDetail {
        val errors =
            ex.bindingResult.fieldErrors.associate { fieldError ->
                fieldError.field to (fieldError.defaultMessage ?: "is invalid")
            }
        return errorResponse(HttpStatus.BAD_REQUEST, "Request validation failed", errors)
    }

    private fun errorResponse(
        status: HttpStatus,
        detail: String?,
        errors: Map<String, String> = emptyMap(),
    ): ProblemDetail {
        val response = ProblemDetail.forStatusAndDetail(status, detail ?: status.reasonPhrase)
        response.title = status.reasonPhrase
        if (errors.isNotEmpty()) {
            response.setProperty("errors", errors)
        }
        return response
    }
}
