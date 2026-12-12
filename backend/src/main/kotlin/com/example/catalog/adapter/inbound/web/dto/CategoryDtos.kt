package com.example.catalog.adapter.inbound.web.dto

import com.example.catalog.adapter.outbound.persistence.repository.CategoryView
import com.example.catalog.application.domain.model.Category
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Data to create or update a category")
data class CategoryRequest(
    @field:NotBlank
    @field:Size(max = 100)
    @field:Schema(example = "Laptops")
    val name: String,
    @field:Schema(description = "Parent category id; omit or null for a root category", example = "2")
    val parentId: Long? = null,
)

@Schema(description = "A category without its children")
data class CategoryResponse(
    val id: Long,
    val name: String,
    val parentId: Long?,
)

@Schema(description = "A category with its nested subcategories")
data class CategoryTreeNode(
    val id: Long,
    val name: String,
    val children: List<CategoryTreeNode>,
)

@Schema(description = "A paginated list of categories")
data class PaginatedCategoryResponse(
    val data: List<CategoryResponse>,
    val total: Int,
    val page: Int,
    val lastPage: Int
)

fun Category.toResponse() = CategoryResponse(id = checkNotNull(id), name = name, parentId = parent?.id)

fun CategoryView.toResponse() = CategoryResponse(id = id, name = name, parentId = parentId)
