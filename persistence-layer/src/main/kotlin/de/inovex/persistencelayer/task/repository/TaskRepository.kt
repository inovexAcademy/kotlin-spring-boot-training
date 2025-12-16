package de.inovex.persistencelayer.task.repository

/**
 * Repository interface for Task persistence operations.
 * Follows the Repository pattern for data access abstraction.
 */
interface TaskRepository {
    /**
     * Saves a new task and returns it with generated ID.
     */
    fun save(task: Task): Task

    /**
     * Finds a task by its ID.
     * @return the task if found, null otherwise
     */
    fun findById(id: Long): Task?

    /**
     * Finds all tasks, optionally filtered by groupId.
     * @param groupId optional filter by group ID
     * @return list of tasks matching the criteria
     */
    fun findAll(groupId: String? = null): List<Task>

    /**
     * Deletes a task by its ID.
     * @return true if task was deleted, false if not found
     */
    fun deleteById(id: Long): Boolean

    /**
     * Checks if a task exists by ID.
     */
    fun existsById(id: Long): Boolean

    /**
     * Counts all tasks, optionally filtered by groupId.
     */
    fun count(groupId: String? = null): Long
}

