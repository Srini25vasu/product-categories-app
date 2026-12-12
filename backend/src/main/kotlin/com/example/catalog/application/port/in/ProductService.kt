package com.example.catalog.application.port.`in`

import com.example.catalog.adapter.`in`.web.dto.ProductRequest
import com.example.catalog.adapter.`in`.web.dto.ProductResponse

interface ProductService {
    fun findAll(categoryId: Long?, includeSubcategories: Boolean): List<ProductResponse>
    fun findById(id: Long): ProductResponse
    fun create(request: ProductRequest): ProductResponse
    fun update(id: Long, updateRequest: ProductRequest): ProductResponse
    fun delete(id: Long)
}
