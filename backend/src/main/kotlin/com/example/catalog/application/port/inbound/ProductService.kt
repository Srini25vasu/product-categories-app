package com.example.catalog.application.port.inbound

import com.example.catalog.adapter.inbound.web.dto.ProductRequest
import com.example.catalog.adapter.inbound.web.dto.ProductResponse

interface ProductService {
    fun findAll(
        categoryId: Long? = null,
        includeSubcategories: Boolean = true,
    ): List<ProductResponse>

    fun findById(id: Long): ProductResponse

    fun create(request: ProductRequest): ProductResponse

    fun update(
        id: Long,
        updateRequest: ProductRequest,
    ): ProductResponse

    fun delete(id: Long)
}
