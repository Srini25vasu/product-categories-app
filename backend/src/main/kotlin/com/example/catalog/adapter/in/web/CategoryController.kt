package com.example.catalog.adapter.`in`.web

import com.example.catalog.adapter.`in`.web.api.CategoryApi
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
): CategoryApi {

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
}
