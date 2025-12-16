package de.inovex.servicelayer.repository

import de.inovex.servicelayer.domain.model.Task
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

/**
 * EXERCISE 2.1: R2DBC Repository with Custom Queries
 * 
 * Demonstrates:
 * - Spring Data R2DBC with Kotlin coroutines
 * - CoroutineCrudRepository provides suspend-based CRUD operations
 * - Custom query methods with @Query annotation
 * - Flow return types for streaming results
 * 
 * CoroutineCrudRepository provides these methods automatically:
 * - suspend fun save(entity: T): T
 * - suspend fun findById(id: ID): T?
 * - suspend fun existsById(id: ID): Boolean
 * - suspend fun deleteById(id: ID)
 * - fun findAll(): Flow<T>
 * - suspend fun count(): Long
 */
@Repository
interface TaskRepository : CoroutineCrudRepository<Task, Long> {

    /**
     * EXERCISE 2.1a: Method naming convention query
     * 
     * Spring Data derives queries from method names automatically.
     * 
     * TODO: Create a method that finds all tasks by groupId.
     * Hint: The method name should follow the pattern findBy<Property>
     * Expected signature: fun findByGroupId(groupId: Long): Flow<Task>
     */
    fun findByGroupId(groupId: Long): Flow<Task>

    /**
     * EXERCISE 2.1b: Additional method-name queries
     * 
     * TODO: Create methods to find tasks by status and priority.
     * Use the same naming convention.
     */
    fun findByStatus(status: String): Flow<Task>
    fun findByPriority(priority: String): Flow<Task>

    /**
     * EXERCISE 2.1c: Ordered query
     * 
     * TODO: Create a method that finds all tasks ordered by createdAt descending.
     * Hint: Use OrderBy<Property>Desc in the method name.
     */
    fun findAllByOrderByCreatedAtDesc(): Flow<Task>

    /**
     * EXERCISE 2.1d: Custom SQL query with @Query
     * 
     * TODO: Implement a search query that finds tasks where:
     * - title contains the query (case-insensitive) OR
     * - description contains the query (case-insensitive)
     * 
     * Hint: Use @Query with H2 SQL syntax:
     * @Query("SELECT * FROM tasks WHERE LOWER(title) LIKE LOWER(CONCAT('%', :query, '%')) OR ...")
     */
    @Query("SELECT * FROM tasks WHERE LOWER(title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(description) LIKE LOWER(CONCAT('%', :query, '%'))")
    fun searchByTitleOrDescription(query: String): Flow<Task>

    /**
     * Provided: Count tasks in a group
     */
    suspend fun countByGroupId(groupId: Long): Long

    /**
     * EXERCISE 2.1e: Complex query with parameters
     * 
     * TODO: Create a query that finds overdue tasks:
     * - due_date is before :now parameter
     * - status is NOT 'DONE' or 'CANCELLED'
     */
    @Query("SELECT * FROM tasks WHERE due_date < :now AND status NOT IN ('DONE', 'CANCELLED')")
    fun findOverdueTasks(now: java.time.Instant): Flow<Task>

    /**
     * Provided: Delete all tasks in a group
     */
    suspend fun deleteByGroupId(groupId: Long)
}
