package com.example.catalog.adapter.inbound.web

import com.example.catalog.adapter.inbound.web.api.CategoryApi
import com.example.catalog.adapter.inbound.web.dto.CategoryRequest
import com.example.catalog.adapter.inbound.web.dto.CategoryResponse
import com.example.catalog.adapter.inbound.web.dto.CategoryTreeNode
import com.example.catalog.adapter.inbound.web.dto.PaginatedCategoryResponse
import com.example.catalog.application.domain.service.CategoryServiceImpl
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Manage the category tree")
class CategoryController(
    private val categoryService: CategoryServiceImpl,
) : CategoryApi {
    override fun findAll(): List<CategoryResponse> = categoryService.findAll()

    override fun getTree(): List<CategoryTreeNode> = categoryService.getTree()

    override fun findById(
        @PathVariable id: Long,
    ): CategoryResponse = categoryService.findById(id)

    override fun getPath(
        @PathVariable id: Long,
    ): List<CategoryResponse> = categoryService.getPath(id)

    override fun create(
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

    override fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: CategoryRequest,
    ): CategoryResponse = categoryService.update(id, request)

    override fun delete(
        @PathVariable id: Long,
    ) = categoryService.delete(id)

    override fun search(@RequestParam(required = false) searchStr: String?,
                        @RequestParam(required = false, defaultValue = "0") page: Int,
                        @RequestParam(required = false, defaultValue = "10") size: Int): ResponseEntity<PaginatedCategoryResponse> {
        val q = searchStr ?: ""
        val pageable = PageRequest.of(page, size)
        val categoriesList = categoryService.search(q, pageable)
        val total = categoryService.countSearch(q)
        val lastPage = if (total == 0) 0 else (total - 1) / size
        val response = PaginatedCategoryResponse(
            data = categoriesList,
            total = total,
            page = page,
            lastPage = lastPage
        )
        return ResponseEntity.ok(response)
    }
}
