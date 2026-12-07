package com.example.catalog.product.repository

import com.example.catalog.product.entities.Product
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<Product, Long> {
    fun existsByCategoryId(categoryId: Long): Boolean

    fun findAllByCategoryIdIn(
      categoryIds: Collection<Long>,
      sort: Sort,
    ): List<Product>
}
