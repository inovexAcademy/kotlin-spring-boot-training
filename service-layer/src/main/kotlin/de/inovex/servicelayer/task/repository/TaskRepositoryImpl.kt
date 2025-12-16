package de.inovex.servicelayer.task.repository

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * In-memory implementation of TaskRepository.
 * Uses thread-safe collections for concurrent access.
 * This is a fake implementation suitable for testing and development.
 */
class TaskRepositoryImpl : TaskRepository {

    private val tasks = ConcurrentHashMap<Long, Task>()
    private val idGenerator = AtomicLong(1L)

    override fun save(task: Task): Task {
        val taskToSave = if (task.id == 0L) {
            // New task - generate ID
            task.copy(
                id = idGenerator.getAndIncrement(),
                updatedAt = java.time.LocalDateTime.now()
            )
        } else {
            // Update existing task
            task.copy(updatedAt = java.time.LocalDateTime.now())
        }
        tasks[taskToSave.id] = taskToSave
        return taskToSave
    }

    override fun findById(id: Long): Task? {
        return tasks[id]
    }

    override fun findAll(groupId: String?): List<Task> {
        return tasks.values
            .filter { task ->
                groupId?.let { task.groupId == it } ?: true
            }
            .sortedByDescending { it.createdAt }
    }

    override fun deleteById(id: Long): Boolean {
        return tasks.remove(id) != null
    }

    override fun existsById(id: Long): Boolean {
        return tasks.containsKey(id)
    }

    override fun count(groupId: String?): Long {
        return findAll(groupId).size.toLong()
    }
}

