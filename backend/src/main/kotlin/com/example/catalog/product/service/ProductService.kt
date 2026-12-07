package com.example.catalog.product.service

import com.example.catalog.category.service.CategoryService
import com.example.catalog.common.NotFoundException
import com.example.catalog.product.service.PriceCalculator
import com.example.catalog.product.dto.Money
import com.example.catalog.product.dto.ProductRequest
import com.example.catalog.product.dto.ProductResponse
import com.example.catalog.product.dto.toResponse
import com.example.catalog.product.entities.Price
import com.example.catalog.product.entities.Product
import com.example.catalog.product.repository.ProductRepository
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
/**
 * Application service for product CRUD and price-conversion-aware updates.
 */
class ProductService(
  private val products: ProductRepository,
  private val categoryService: CategoryService,
  private val priceCalculator: PriceCalculator,
) {
    /**
     * Lists products, optionally restricted to a category. With [includeSubcategories], products of
     * all categories below [categoryId] are included as well.
     * @param categoryId The id of the category to filter by, or null to include all categories
     * @param includeSubcategories Whether to include products from subcategories of the specified category
     * @return A list of product responses
     */
    fun findAll(
        categoryId: Long? = null,
        includeSubcategories: Boolean = true,
    ): List<ProductResponse> {
        if (categoryId == null) return products.findAll(BY_NAME).map { it.toResponse() }

        val categoryIds =
            if (includeSubcategories) {
                categoryService.getSubtreeIds(categoryId)
            } else {
                listOf(categoryService.findById(categoryId).id)
            }
        return products.findAllByCategoryIdIn(categoryIds, BY_NAME).map { it.toResponse() }
    }

    /** Returns one product by id, or throws [NotFoundException]. */
    fun findById(id: Long): ProductResponse = getProduct(id).toResponse()

    /** Creates a product and calculates/stores its EUR value from the submitted price. */
    @Transactional
    fun create(request: ProductRequest): ProductResponse {
            val product =
          Product(
            name = request.name.trim(),
            description = request.description?.trim(),
            category = categoryService.getCategory(request.categoryId),
            price = priceCalculator.calculate(request.price.amount, request.price.currency),
          )
        return products.save(product).toResponse()
    }

    /** The euro price is only recalculated (with the current rate) if the amount or currency changed. */
    @Transactional
    fun update(
      id: Long,
      request: ProductRequest,
    ): ProductResponse {
        val product = getProduct(id)
        product.name = request.name.trim()
        product.description = request.description?.trim()
        product.category = categoryService.getCategory(request.categoryId)
        if (product.price.differsFrom(request.price)) {
            product.price = priceCalculator.calculate(request.price.amount, request.price.currency)
        }
        return product.toResponse()
    }

    /** Deletes a product by id, or throws [NotFoundException] if it does not exist. */
    @Transactional
    fun delete(id: Long) = products.delete(getProduct(id))

    /** Loads a product entity by id, or throws [NotFoundException]. */
    private fun getProduct(id: Long): Product =
        products.findByIdOrNull(id) ?: throw NotFoundException("Product $id not found")

    /** Compares user input to the stored price, ignoring currency letter case. */
    private fun Price.differsFrom(money: Money) =
        amount.compareTo(money.amount) != 0 || !currency.equals(money.currency, ignoreCase = true)

    private companion object {
        val BY_NAME: Sort = Sort.by("name")
    }
}
