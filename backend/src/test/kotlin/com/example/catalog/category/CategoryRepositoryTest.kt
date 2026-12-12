package com.example.catalog.category

import com.example.catalog.adapter.outbound.persistence.repository.CategoryRepository
import com.example.catalog.application.domain.model.Category
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@DataJpaTest
@ActiveProfiles("test")
class CategoryRepositoryTest(
    @Autowired private val categories: CategoryRepository,
) {
    private lateinit var electronics: Category
    private lateinit var computers: Category
    private lateinit var laptops: Category
    private lateinit var books: Category

    @BeforeEach
    fun setUp() {
        electronics = categories.save(Category("Electronics"))
        computers = categories.save(Category("Computers", parent = electronics))
        laptops = categories.save(Category("Laptops", parent = computers))
        books = categories.save(Category("Books"))
        categories.flush()
    }

    @Test
    fun `path is ordered from the root down to the category`() {
        val path = categories.findPathFromRoot(laptops.id!!)

        assertEquals(listOf("Electronics", "Computers", "Laptops"), path.map { it.name })
        assertEquals(listOf(null, electronics.id, computers.id), path.map { it.parentId })
    }

    @Test
    fun `path of a root category contains only the category`() {
        assertEquals(listOf("Books"), categories.findPathFromRoot(books.id!!).map { it.name })
    }

    @Test
    fun `path of an unknown category is empty`() {
        assertTrue(categories.findPathFromRoot(-1).isEmpty())
    }

    @Test
    fun `subtree contains the category and all its descendants`() {
        val subtree = categories.findSubtreeIds(electronics.id!!)

        assertEquals(setOf(electronics.id, computers.id, laptops.id), subtree.toSet())
    }

    @Test
    fun `subtree of a leaf contains only the leaf`() {
        assertEquals(listOf(laptops.id), categories.findSubtreeIds(laptops.id!!))
    }
}
