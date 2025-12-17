package de.inovex.servicelayer.repository

import de.inovex.servicelayer.domain.model.Task
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

/**
 * Reactive repository for Task entities.
 * 
 * Demonstrates:
 * - Spring Data R2DBC with Kotlin coroutines
 * - CoroutineCrudRepository for suspend-based CRUD operations
 * - Custom query methods with @Query annotation
 * - Flow return types for streaming results
 */
@Repository
interface TaskRepository : CoroutineCrudRepository<Task, Long> {

    /**
     * Find all tasks belonging to a specific group.
     */
    fun findByGroupId(groupId: Long): Flow<Task>

    /**
     * Find all tasks with a specific status.
     */
    fun findByStatus(status: String): Flow<Task>

    /**
     * Find all tasks with a specific priority.
     */
    fun findByPriority(priority: String): Flow<Task>

    /**
     * Find all tasks ordered by creation date descending.
     */
    fun findAllByOrderByCreatedAtDesc(): Flow<Task>

    /**
     * Search tasks by title containing the query (case-insensitive).
     */
    @Query("SELECT * FROM tasks WHERE LOWER(title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(description) LIKE LOWER(CONCAT('%', :query, '%'))")
    fun searchByTitleOrDescription(query: String): Flow<Task>

    /**
     * Count tasks in a specific group.
     */
    suspend fun countByGroupId(groupId: Long): Long

    /**
     * Find overdue tasks (due date before now and not completed).
     */
    @Query("SELECT * FROM tasks WHERE due_date < :now AND status NOT IN ('DONE', 'CANCELLED')")
    fun findOverdueTasks(now: java.time.Instant): Flow<Task>

    /**
     * Delete all tasks in a group.
     */
    suspend fun deleteByGroupId(groupId: Long)
}

