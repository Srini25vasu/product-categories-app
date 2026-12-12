package com.example.catalog.adapter.`in`.web

import com.example.catalog.adapter.`in`.web.dto.CategoryRequest
import com.example.catalog.adapter.`in`.web.dto.CategoryResponse
import com.example.catalog.adapter.`in`.web.dto.CategoryTreeNode
import com.example.catalog.application.domain.service.CategoryServiceImpl
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Manage the category tree")
class CategoryController(
    private val categoryService: CategoryServiceImpl,
) {
    @GetMapping
    @Operation(summary = "List all categories as a flat list, sorted by name")
    fun findAll(): List<CategoryResponse> = categoryService.findAll()

    @GetMapping("/tree")
    @Operation(summary = "Get the full category tree", description = "Root categories with nested subcategories.")
    fun getTree(): List<CategoryTreeNode> = categoryService.getTree()

    @GetMapping("/{id}")
    @Operation(summary = "Get a category")
    @ApiResponse(responseCode = "200", description = "Category found")
    @ApiResponse(responseCode = "404", description = "Category not found")
    fun findById(
      @PathVariable id: Long,
    ): CategoryResponse = categoryService.findById(id)

    @GetMapping("/{id}/path")
    @Operation(
        summary = "Get the full path of a category",
        description = "The categories from the root down to and including the requested category.",
    )
    @ApiResponse(responseCode = "200", description = "Path found")
    @ApiResponse(responseCode = "404", description = "Category not found")
    fun getPath(
      @PathVariable id: Long,
    ): List<CategoryResponse> = categoryService.getPath(id)

    @PostMapping
    @Operation(summary = "Create a category")
    @ApiResponse(responseCode = "201", description = "Category created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Parent category not found")
    fun create(
      @Valid @RequestBody request: CategoryRequest,
    ): ResponseEntity<CategoryResponse> {
        val created = categoryService.create(request)
        val location =
            ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id)
                .toUri()
        return ResponseEntity.created(location).body(created)
    }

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
    ): CategoryResponse = categoryService.update(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an empty category", description = "Fails if it has subcategories or products.")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "Category has subcategories or products")
    fun delete(
      @PathVariable id: Long,
    ) = categoryService.delete(id)
}
