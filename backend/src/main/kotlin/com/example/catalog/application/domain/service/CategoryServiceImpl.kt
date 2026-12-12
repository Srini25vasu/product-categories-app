package com.example.catalog.application.domain.service

import com.example.catalog.adapter.inbound.web.dto.CategoryRequest
import com.example.catalog.adapter.inbound.web.dto.CategoryResponse
import com.example.catalog.adapter.inbound.web.dto.CategoryTreeNode
import com.example.catalog.adapter.inbound.web.dto.toResponse
import com.example.catalog.adapter.outbound.persistence.repository.CategoryRepository
import com.example.catalog.adapter.outbound.persistence.repository.ProductRepository
import com.example.catalog.application.domain.model.Category
import com.example.catalog.application.port.inbound.CatalogService
import com.example.catalog.common.ConflictException
import com.example.catalog.common.NotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.collections.orEmpty

/**
 * Application service for category CRUD plus Categories tree-oriented operations.
 */
@Service
@Transactional(readOnly = true)
class CategoryServiceImpl(
    private val categories: CategoryRepository,
    private val products: ProductRepository,
) : CatalogService {
    /**
     * Returns all categories sorted alphabetically.
     * */
    override fun findAll(): List<CategoryResponse> = categories.findAll(BY_NAME).map { it.toResponse() }

    /** @Param id The id of the category to find
     * @return one category by id, or throws [com.example.catalog.common.NotFoundException].
     * */
    override fun findById(id: Long): CategoryResponse = getCategory(id).toResponse()

    /**
     *  Builds the whole category tree from a single query; the tree is expected to stay small.
     *  @return A list of root category tree nodes with nested children.
     *  */
    override fun getTree(): List<CategoryTreeNode> {
        val childrenByParentId = categories.findAll(BY_NAME).groupBy { it.parent?.id }

        fun subtree(parentId: Long?): List<CategoryTreeNode> =
            childrenByParentId[parentId].orEmpty().map { category ->
                CategoryTreeNode(id = checkNotNull(category.id), name = category.name, children = subtree(category.id))
            }

        return subtree(parentId = null)
    }

    /**
     * @param id The id of the category
     * @return The categories from the root down to (and including) the category with the given [id].
     *  */
    override fun getPath(id: Long): List<CategoryResponse> =
        categories
            .findPathFromRoot(id)
            .ifEmpty { throw categoryNotFound(id) }
            .map { it.toResponse() }

    /** Ids of the category with the given [id] and all its descendants. */
    override fun getSubtreeIds(id: Long): List<Long> =
        categories.findSubtreeIds(id).ifEmpty { throw categoryNotFound(id) }

    /** @param request The category request containing the name and optional parent ID
     * @return The created category response
     * Creates a category, optionally attached to an existing parent category.
     */
    @Transactional
    override fun create(request: CategoryRequest): CategoryResponse {
        val parent = request.parentId?.let(::getCategory)
        return categories.save(Category(name = request.name.trim(), parent = parent)).toResponse()
    }

    /** Renames a category and/or moves it under a new parent (without creating cycles). */
    @Transactional
    override fun update(
        id: Long,
        request: CategoryRequest,
    ): CategoryResponse {
        val category = getCategory(id)
        val newParent = request.parentId?.let { getCategory(it) }
        if (newParent != null) ensureNotInSubtree(newParentId = checkNotNull(newParent.id), categoryId = id)

        category.name = request.name.trim()
        category.parent = newParent
        return category.toResponse()
    }

    /** Only empty leaf categories can be deleted, so products are never removed implicitly. */
    @Transactional
    override fun delete(id: Long) {
        val category = getCategory(id)
        if (categories.existsByParentId(id)) {
            throw ConflictException("Category $id has subcategories; delete or move them first")
        }
        if (products.existsByCategoryId(id)) {
            throw ConflictException("Category $id still contains products; delete or move them first")
        }
        try {
            categories.delete(category)
            categories.flush()
        } catch (_: DataIntegrityViolationException) {
            throw ConflictException("Category $id is no longer empty; delete or move dependents first")
        }
    }

    /** Loads a category entity by id, or throws [com.example.catalog.common.NotFoundException]. */
    override fun getCategory(id: Long): Category = categories.findByIdOrNull(id) ?: throw categoryNotFound(id)

    override fun search(searchStr: String?, pageable: Pageable): List<CategoryResponse> {
        return categories.search(searchStr, pageable).map { it.toResponse() }
    }

    override fun countSearch(searchStr: String?): Int {
        return categories.countSearch(searchStr)
    }


    /** Prevents moving a category below itself or one of its descendants. */
    private fun ensureNotInSubtree(
        newParentId: Long,
        categoryId: Long,
    ) {
        if (categories.findPathFromRoot(newParentId).any { it.id == categoryId }) {
            throw ConflictException("Category $categoryId cannot be moved below itself or one of its subcategories")
        }
    }

    /** Creates a standard "category not found" exception. */
    private fun categoryNotFound(id: Long) = NotFoundException("Category $id not found")

    private companion object {
        val BY_NAME: Sort = Sort.by("name")
    }
}
