package com.example.catalog.application.port.inbound

import com.example.catalog.adapter.inbound.web.dto.CategoryRequest
import com.example.catalog.adapter.inbound.web.dto.CategoryResponse
import com.example.catalog.adapter.inbound.web.dto.CategoryTreeNode
import com.example.catalog.application.domain.model.Category

interface CatalogService {
    /**
     * Returns all categories sorted alphabetically.
     * */
    fun findAll(): List<CategoryResponse>

    fun findById(id: Long): CategoryResponse

    fun getTree(): List<CategoryTreeNode>

    fun getPath(id: Long): List<CategoryResponse>

    fun getSubtreeIds(id: Long): List<Long>

    fun create(createCategory: CategoryRequest): CategoryResponse

    fun update(
        id: Long,
        updateCategory: CategoryRequest,
    ): CategoryResponse

    fun delete(id: Long)

    fun getCategory(id: Long): Category
}
