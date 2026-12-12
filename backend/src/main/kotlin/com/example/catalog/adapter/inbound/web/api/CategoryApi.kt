package com.example.catalog.adapter.inbound.web.api

import com.example.catalog.adapter.inbound.web.dto.CategoryRequest
import com.example.catalog.adapter.inbound.web.dto.CategoryResponse
import com.example.catalog.adapter.inbound.web.dto.CategoryTreeNode
import com.example.catalog.adapter.inbound.web.dto.PaginatedCategoryResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus

interface CategoryApi {
    @GetMapping
    @Operation(summary = "List all categories as a flat list, sorted by name")
    fun findAll(): List<CategoryResponse>

    @GetMapping("/tree")
    @Operation(summary = "Get the full category tree", description = "Root categories with nested subcategories.")
    fun getTree(): List<CategoryTreeNode>

    @GetMapping("/{id}")
    @Operation(summary = "Get a category")
    @ApiResponse(responseCode = "200", description = "Category found")
    @ApiResponse(responseCode = "404", description = "Category not found")
    fun findById(
        @PathVariable id: Long,
    ): CategoryResponse

    @GetMapping("/{id}/path")
    @Operation(
        summary = "Get the full path of a category",
        description = "The categories from the root down to and including the requested category.",
    )
    @ApiResponse(responseCode = "200", description = "Path found")
    @ApiResponse(responseCode = "404", description = "Category not found")
    fun getPath(
        @PathVariable id: Long,
    ): List<CategoryResponse>

    @PostMapping
    @Operation(summary = "Create a category")
    @ApiResponse(responseCode = "201", description = "Category created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Parent category not found")
    fun create(
        @Valid @RequestBody request: CategoryRequest,
    ): ResponseEntity<CategoryResponse>

    @PutMapping("/{id}")
    @Operation(summary = "Rename a category or move it to another parent")
    @ApiResponse(responseCode = "200", description = "Category updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Category or parent category not found")
    @ApiResponse(
        responseCode = "409",
        description = "The new parent is the category itself or one of its subcategories",
    )
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: CategoryRequest,
    ): CategoryResponse

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an empty category", description = "Fails if it has subcategories or products.")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "Category has subcategories or products")
    fun delete(
        @PathVariable id: Long,
    )

    @GetMapping("/search")
    @Operation(summary = "Search categories by name", description = "Returns a paginated list of categories matching the search string.")
    fun search(
        @RequestParam searchStr: String?,
        @RequestParam page: Int,
        @RequestParam size: Int
    ): ResponseEntity<PaginatedCategoryResponse>
}
