package de.inovex.weblayer.task.service

import de.inovex.weblayer.group.service.GroupService
import de.inovex.weblayer.task.dto.CreateTaskRequest
import de.inovex.weblayer.task.dto.TaskResponse
import de.inovex.weblayer.task.dto.UpdateTaskRequest
import de.inovex.weblayer.task.model.TaskPriority
import de.inovex.weblayer.task.model.TaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * EXERCISE 1.5: In-Memory Task Service Implementation
 * 
 * Implement CRUD operations using ConcurrentHashMap for storage.
 * 
 * Key concepts:
 * - ConcurrentHashMap: Thread-safe map, use map[key] for get/set
 * - AtomicLong: Thread-safe ID generator, use incrementAndGet()
 * - Flow: Reactive stream, create with .asFlow()
 * - copy(): Create modified copy of data class
 */
@Service
class InMemoryTaskService(
    private val groupService: GroupService
) : TaskService {

    private val tasks = ConcurrentHashMap<Long, TaskData>()
    private val idGenerator = AtomicLong(0)

    /**
     * Internal data class for storing task data.
     */
    private data class TaskData(
        val id: Long,
        val title: String,
        val description: String?,
        val priority: TaskPriority,
        val status: TaskStatus,
        val tags: Set<String>,
        val groupId: Long?,
        val createdAt: Instant,
        val updatedAt: Instant,
        val dueDate: Instant?
    )

    /**
     * EXERCISE 1.5a: Create a new task
     * 
     * Steps:
     * 1. Generate a unique ID
     * 2. Create TaskData from the request (new tasks start with TODO status)
     * 3. Store in the map
     * 4. Return as TaskResponse
     * 
     * Hints:
     * - Use Instant.now() for timestamps
     * - Add delay(10) to simulate async behavior
     */
    override suspend fun create(request: CreateTaskRequest): TaskResponse {
        TODO("Exercise 1.5a: Implement create")
    }

    /**
     * EXERCISE 1.5b: Find all tasks
     * 
     * Steps:
     * 1. Get all values from the map
     * 2. Sort by createdAt descending (newest first)
     * 3. Convert to Flow
     * 4. Filter by groupId if provided (null means no filter)
     * 5. Map each TaskData to TaskResponse
     * 
     * Hints:
     * - Collection.sortedByDescending { } for sorting
     * - Collection.asFlow() to create a Flow
     * - Flow.filter { } and Flow.map { } for transformations
     */
    override fun findAll(groupId: Long?): Flow<TaskResponse> {
        TODO("Exercise 1.5b: Implement findAll")
    }

    /**
     * EXERCISE 1.5c: Find task by ID
     * 
     * Return the task if found, null otherwise.
     * 
     * Hints:
     * - map[key] returns null if not found
     * - Use ?. for safe call on nullable
     */
    override suspend fun findById(id: Long): TaskResponse? {
        TODO("Exercise 1.5c: Implement findById")
    }

    /**
     * EXERCISE 1.5d: Update an existing task
     * 
     * Steps:
     * 1. Find existing task, return null if not found
     * 2. Create updated copy using non-null request values
     * 3. Update the updatedAt timestamp
     * 4. Store the updated task
     * 5. Return as TaskResponse
     * 
     * Hints:
     * - Elvis operator: request.field ?: existing.field
     * - data class copy() creates a modified copy
     */
    override suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse? {
        TODO("Exercise 1.5d: Implement update")
    }

    /**
     * EXERCISE 1.5e: Delete a task
     * 
     * Return true if deleted, false if not found.
     * 
     * Hints:
     * - ConcurrentHashMap.remove(key) returns the removed value or null
     */
    override suspend fun delete(id: Long): Boolean {
        TODO("Exercise 1.5e: Implement delete")
    }

    /**
     * EXERCISE 1.5f: Search tasks
     * 
     * Find tasks where title or description contains the query (case-insensitive).
     * 
     * Hints:
     * - String.lowercase() for case-insensitive comparison
     * - String.contains() for substring matching
     * - Handle nullable description with ?. or == true
     */
    override fun search(query: String): Flow<TaskResponse> {
        TODO("Exercise 1.5f: Implement search")
    }

    /**
     * Extension function to convert TaskData to TaskResponse.
     * PROVIDED - use this in your implementations.
     */
    private fun TaskData.toResponse(): TaskResponse {
        return TaskResponse(
            id = id,
            title = title,
            description = description,
            priority = priority,
            status = status,
            tags = tags,
            groupId = groupId,
            groupName = null,
            createdAt = createdAt,
            updatedAt = updatedAt,
            dueDate = dueDate
        )
    }
}
