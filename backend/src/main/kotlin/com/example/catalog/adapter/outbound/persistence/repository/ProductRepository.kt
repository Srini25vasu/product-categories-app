package com.example.catalog.adapter.outbound.persistence.repository

import com.example.catalog.application.domain.model.Product
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<Product, Long> {
    fun existsByCategoryId(categoryId: Long): Boolean

    fun findAllByCategoryIdIn(
        categoryIds: Collection<Long>,
        sort: Sort,
    ): List<Product>
}
