package com.example.catalog.adapter.outbound.persistence.repository

import com.example.catalog.application.domain.model.Category
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface CategoryRepository : JpaRepository<Category, Long> {
    fun existsByParentId(parentId: Long): Boolean

    /**
     * Returns the category with the given [id] and all its ancestors, ordered from the root
     * down to the category itself. Empty if the category does not exist.
     */
    @Query(
        nativeQuery = true,
        value = """
            WITH RECURSIVE ancestor (id, name, parent_id, distance) AS (
                SELECT id, name, parent_id, 0 FROM category WHERE id = :id
                UNION ALL
                SELECT c.id, c.name, c.parent_id, a.distance + 1
                FROM category c JOIN ancestor a ON c.id = a.parent_id
            )
            SELECT id, name, parent_id AS parentId FROM ancestor ORDER BY distance DESC
        """,
    )
    fun findPathFromRoot(id: Long): List<CategoryView>

    /** Returns the ids of the category with the given [id] and all its descendants. */
    @Query(
        nativeQuery = true,
        value = """
            WITH RECURSIVE subtree (id) AS (
                SELECT id FROM category WHERE id = :id
                UNION ALL
                SELECT c.id FROM category c JOIN subtree s ON c.parent_id = s.id
            )
            SELECT id FROM subtree
        """,
    )
    fun findSubtreeIds(id: Long): List<Long>

    @Query(
        nativeQuery = true,
        value = """
            SELECT id, name, parent_id AS parentId
            FROM category
            WHERE name ILIKE %:searchStr%
            ORDER BY name
        """
    )
    fun search(searchStr: String?, pageable: Pageable): List<CategoryView>

    @Query(
        nativeQuery = true,
        value = """
            SELECT COUNT(*)
            FROM category
            WHERE name ILIKE %:searchStr%
        """
    )
    fun countSearch(searchStr: String?): Int
}

/** Read-only projection of a category row. */
interface CategoryView {
    val id: Long
    val name: String
    val parentId: Long?
}
