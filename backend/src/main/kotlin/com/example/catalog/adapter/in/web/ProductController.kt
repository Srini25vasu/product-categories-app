package com.example.catalog.adapter.`in`.web

import com.example.catalog.adapter.`in`.web.api.ProductApi
import com.example.catalog.adapter.`in`.web.dto.ProductRequest
import com.example.catalog.adapter.`in`.web.dto.ProductResponse
import com.example.catalog.application.domain.service.ProductServiceImpl
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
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
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Manage products; prices in other currencies are converted to EUR")
class ProductController(
    private val productService: ProductServiceImpl,
): ProductApi {

    override fun findAll(
        @Parameter(description = "Only return products in this category")
        @RequestParam(required = false)
        categoryId: Long?,
        @Parameter(description = "Also return products of all subcategories of `categoryId`")
        @RequestParam(defaultValue = "true")
        includeSubcategories: Boolean,
    ): List<ProductResponse> = productService.findAll(categoryId, includeSubcategories)

    override fun findById(
      @PathVariable id: Long,
    ): ProductResponse = productService.findById(id)

    override fun create(
      @Valid @RequestBody request: ProductRequest,
    ): ResponseEntity<ProductResponse> {
        val created = productService.create(request)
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
      @Valid @RequestBody request: ProductRequest,
    ): ProductResponse = productService.update(id, request)

    override fun delete(
      @PathVariable id: Long,
    ) = productService.delete(id)
}
