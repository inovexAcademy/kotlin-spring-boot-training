package de.inovex.persistencelayer.repository

import de.inovex.persistencelayer.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Modifying
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.time.Instant

/**
 * Task Repository with R2DBC.
 * 
 * CoroutineCrudRepository provides:
 * - suspend fun save(entity: T): T
 * - suspend fun findById(id: ID): T?
 * - suspend fun existsById(id: ID): Boolean
 * - suspend fun deleteById(id: ID)
 * - fun findAll(): Flow<T>
 * - suspend fun count(): Long
 * 
 * Spring Data R2DBC derives queries from method names:
 * - findBy<Property> creates WHERE clause
 * - OrderBy<Property>Desc creates ORDER BY
 */
@Repository
interface TaskRepository : CoroutineCrudRepository<TaskEntity, Long> {

    // =========================================================================
    // PROVIDED: Basic derived queries (study these patterns)
    // =========================================================================

    /**
     * Find all tasks belonging to a specific group.
     * Derived query: WHERE group_id = :groupId
     */
    fun findByGroupId(groupId: Long): Flow<TaskEntity>

    /**
     * Find all tasks with a specific status.
     */
    fun findByStatus(status: String): Flow<TaskEntity>

    /**
     * Find all tasks ordered by creation date descending.
     */
    fun findAllByOrderByCreatedAtDesc(): Flow<TaskEntity>

    /**
     * Custom SQL query for text search.
     */
    @Query("""
        SELECT * FROM tasks 
        WHERE LOWER(title) LIKE LOWER(CONCAT('%', :query, '%')) 
           OR LOWER(description) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    fun searchByTitleOrDescription(query: String): Flow<TaskEntity>

    /**
     * Count tasks in a specific group.
     */
    suspend fun countByGroupId(groupId: Long): Long

    // =========================================================================
    // EXERCISE 3.2: Complex Repository Queries
    // =========================================================================

    /**
     * EXERCISE 3.2a: Find overdue tasks
     * 
     * TODO: Write a @Query that finds tasks where:
     * - due_date is before the given timestamp
     * - status is NOT 'DONE' or 'CANCELLED' (not terminal)
     * 
     * Hint: Use NOT IN ('DONE', 'CANCELLED') for status check
     */
    @Query("TODO: Exercise 3.2a - Write query to find overdue tasks")
    fun findOverdueTasks(now: Instant): Flow<TaskEntity>

    /**
     * EXERCISE 3.2b: Find tasks with pagination
     * 
     * TODO: Write a @Query that:
     * - Filters by priority
     * - Orders by created_at descending
     * - Limits results with LIMIT and OFFSET
     * 
     * Hint: Use LIMIT :limit OFFSET :offset in SQL
     */
    @Query("TODO: Exercise 3.2b - Write query with pagination")
    fun findByPriorityWithPagination(
        priority: String,
        limit: Int,
        offset: Int
    ): Flow<TaskEntity>

    /**
     * EXERCISE 3.2c: Find tasks due within a date range
     * 
     * TODO: Write a @Query that finds tasks with:
     * - due_date BETWEEN :start AND :end
     * - Order by due_date ascending (soonest first)
     */
    @Query("TODO: Exercise 3.2c - Write query for date range")
    fun findTasksDueBetween(start: Instant, end: Instant): Flow<TaskEntity>

    // =========================================================================
    // EXERCISE 3.3: Batch Operations
    // =========================================================================

    /**
     * EXERCISE 3.3a: Batch update status
     * 
     * TODO: Write a @Modifying @Query that updates status for multiple tasks.
     * 
     * Note: @Modifying is required for UPDATE/DELETE queries.
     * Returns the number of affected rows.
     * 
     * Hint: Use WHERE id IN (:ids) for multiple IDs
     */
    @Modifying
    @Query("TODO: Exercise 3.3a - Write UPDATE query for batch status change")
    suspend fun updateStatusForIds(ids: List<Long>, newStatus: String): Int

    /**
     * EXERCISE 3.3b: Delete tasks by group
     * 
     * TODO: Write a @Modifying @Query that deletes all tasks in a group.
     * Returns the number of deleted rows.
     */
    @Modifying
    @Query("TODO: Exercise 3.3b - Write DELETE query for group")
    suspend fun deleteAllByGroupId(groupId: Long): Int

    /**
     * EXERCISE 3.3c: Batch update priority
     * 
     * TODO: Write a @Modifying @Query that:
     * - Updates priority for all tasks with old priority
     * - Also updates the updated_at timestamp
     */
    @Modifying
    @Query("TODO: Exercise 3.3c - Write UPDATE query to change priority")
    suspend fun updatePriority(oldPriority: String, newPriority: String, updatedAt: Instant): Int
}
