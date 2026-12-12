package com.example.catalog.application.port.`in`

import com.example.catalog.application.domain.model.Category
import com.example.catalog.adapter.`in`.web.dto.CategoryRequest
import com.example.catalog.adapter.`in`.web.dto.CategoryResponse
import com.example.catalog.adapter.`in`.web.dto.CategoryTreeNode

interface CatalogService {
    /**
     * Returns all categories sorted alphabetically.
     * */
    fun findAll(): List<CategoryResponse>
    fun findById(id: Long): CategoryResponse
    fun getTree(): List<CategoryTreeNode>
    fun getPath(): List<CategoryResponse>
    fun getSubTreeIds(id: Long): List<Long>
    fun create(createCategory: CategoryRequest): CategoryResponse
    fun update(id: Long, updateCategory: CategoryRequest): CategoryResponse
    fun delete(id: Long)
    fun getCategory(id: Long): Category
}
