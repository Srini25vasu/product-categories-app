package com.example.catalog.category

import com.example.catalog.createAndGetId
import com.example.catalog.createCategory
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.matchesPattern
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryApiTest(
    @Autowired private val mockMvc: MockMvc,
) {
    @Test
    fun `creates a category and returns its location`() {
        mockMvc
            .post("/api/v1/categories") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"  Electronics  "}"""
            }.andExpect {
                status { isCreated() }
                header { string("Location", matchesPattern(".*/api/v1/categories/\\d+")) }
                jsonPath("$.name") { value("Electronics") }
                jsonPath("$.parentId") { value(null) }
            }
    }

    @Test
    fun `returns the category tree with nested children sorted by name`() {
        val electronics = mockMvc.createCategory("Electronics")
        mockMvc.createCategory("Phones", electronics)
        mockMvc.createCategory("Computers", electronics)
        mockMvc.createCategory("Books")

        mockMvc.get("/api/v1/categories/tree").andExpect {
            status { isOk() }
            jsonPath("$[*].name") { value(contains("Books", "Electronics")) }
            jsonPath("$[1].children[*].name") { value(contains("Computers", "Phones")) }
            jsonPath("$[1].children[0].children") { isEmpty() }
        }
    }

    @Test
    fun `returns the full path from the root`() {
        val electronics = mockMvc.createCategory("Electronics")
        val computers = mockMvc.createCategory("Computers", electronics)
        val laptops = mockMvc.createCategory("Laptops", computers)

        mockMvc.get("/api/v1/categories/$laptops/path").andExpect {
            status { isOk() }
            jsonPath("$[*].name") { value(contains("Electronics", "Computers", "Laptops")) }
        }
    }

    @Test
    fun `moves a category to another parent`() {
        val electronics = mockMvc.createCategory("Electronics")
        val gadgets = mockMvc.createCategory("Gadgets")

        mockMvc
            .put("/api/v1/categories/$gadgets") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"Gadgets","parentId":$electronics}"""
            }.andExpect {
                status { isOk() }
                jsonPath("$.parentId") { value(electronics) }
            }
    }

    @Test
    fun `rejects moving a category below its own subcategory`() {
        val electronics = mockMvc.createCategory("Electronics")
        val computers = mockMvc.createCategory("Computers", electronics)

        mockMvc
            .put("/api/v1/categories/$electronics") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"Electronics","parentId":$computers}"""
            }.andExpect { status { isConflict() } }

        mockMvc
            .put("/api/v1/categories/$electronics") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"Electronics","parentId":$electronics}"""
            }.andExpect { status { isConflict() } }
    }

    @Test
    fun `rejects deleting a category that has subcategories or products`() {
        val electronics = mockMvc.createCategory("Electronics")
        val phones = mockMvc.createCategory("Phones", electronics)
        mockMvc.createAndGetId(
            "/api/v1/products",
            """{"name":"Phone","categoryId":$phones,"price":{"amount":100,"currency":"EUR"}}""",
        )

        mockMvc.delete("/api/v1/categories/$electronics").andExpect {
            status { isConflict() }
            jsonPath("$.message") { value("Category $electronics has subcategories; delete or move them first") }
        }
        mockMvc.delete("/api/v1/categories/$phones").andExpect { status { isConflict() } }
    }

    @Test
    fun `deletes an empty category`() {
        val books = mockMvc.createCategory("Books")

        mockMvc.delete("/api/v1/categories/$books").andExpect { status { isNoContent() } }
        mockMvc.get("/api/v1/categories/$books").andExpect { status { isNotFound() } }
    }

    @Test
    fun `returns validation errors per field`() {
        mockMvc
            .post("/api/v1/categories") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":" "}"""
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.errors.name") { exists() }
            }
    }

    @Test
    fun `returns 404 for an unknown parent`() {
        mockMvc
            .post("/api/v1/categories") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"name":"Orphan","parentId":999999}"""
            }.andExpect {
                status { isNotFound() }
                jsonPath("$.message") { value("Category 999999 not found") }
            }
    }
}
