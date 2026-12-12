package com.example.catalog.application.domain.service

import com.example.catalog.adapter.outbound.persistence.repository.ProductRepository
import com.example.catalog.application.domain.model.Price
import com.example.catalog.application.domain.model.Product
import com.example.catalog.common.NotFoundException
import com.example.catalog.adapter.inbound.web.dto.Money
import com.example.catalog.adapter.inbound.web.dto.ProductRequest
import com.example.catalog.adapter.inbound.web.dto.ProductResponse
import com.example.catalog.adapter.inbound.web.dto.toResponse
import com.example.catalog.application.port.inbound.ProductService
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
/**
 * Application service for product CRUD and price-conversion-aware updates.
 */
class ProductServiceImpl(
    private val products: ProductRepository,
    private val categoryService: CategoryServiceImpl,
    private val priceCalculator: PriceCalculator,
) : ProductService{
    /**
     * Lists products, optionally restricted to a category. With [includeSubcategories], products of
     * all categories below [categoryId] are included as well.
     * @param categoryId The id of the category to filter by, or null to include all categories
     * @param includeSubcategories Whether to include products from subcategories of the specified category
     * @return A list of product responses
     */
    override fun findAll(
        categoryId: Long?,
        includeSubcategories: Boolean,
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

    /** Returns one product by id, or throws [com.example.catalog.common.NotFoundException]. */
    override fun findById(id: Long): ProductResponse = getProduct(id).toResponse()

    /** Creates a product and calculates/stores its EUR value from the submitted price. */
    @Transactional
    override fun create(request: ProductRequest): ProductResponse {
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
    override fun update(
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

    /** Deletes a product by id, or throws [com.example.catalog.common.NotFoundException] if it does not exist. */
    @Transactional
    override fun delete(id: Long) = products.delete(getProduct(id))

    /** Loads a product entity by id, or throws [com.example.catalog.common.NotFoundException]. */
    private fun getProduct(id: Long): Product =
        products.findByIdOrNull(id) ?: throw NotFoundException("Product $id not found")

    /** Compares user input to the stored price, ignoring currency letter case. */
    private fun Price.differsFrom(money: Money) =
        amount.compareTo(money.amount) != 0 || !currency.equals(money.currency, ignoreCase = true)

    private companion object {
        val BY_NAME: Sort = Sort.by("name")
    }
}
