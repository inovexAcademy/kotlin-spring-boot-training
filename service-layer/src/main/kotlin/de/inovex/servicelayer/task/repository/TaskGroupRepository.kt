package de.inovex.servicelayer.task.repository

/**
 * Repository interface for TaskGroup persistence operations.
 */
interface TaskGroupRepository {
    /**
     * Finds a task group by its ID.
     * @return the group if found, null otherwise
     */
    fun findById(id: String): TaskGroup?

    /**
     * Saves a task group.
     */
    fun save(group: TaskGroup): TaskGroup

    /**
     * Checks if a task group exists by ID.
     */
    fun existsById(id: String): Boolean

    /**
     * Finds all task groups.
     */
    fun findAll(): List<TaskGroup>
}

