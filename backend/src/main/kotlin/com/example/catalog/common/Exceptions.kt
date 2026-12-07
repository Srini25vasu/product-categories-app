package com.example.catalog.common

/**
 * The requested resource does not exist. Mapped to HTTP 404.
 */
class NotFoundException(
    message: String,
) : RuntimeException(message)

/** The request conflicts with the current state of the catalog. Mapped to HTTP 409. */
class ConflictException(
    message: String,
) : RuntimeException(message)
