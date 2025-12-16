package de.inovex.servicelayer.task.helper

import de.inovex.servicelayer.task.repository.TaskGroup
import de.inovex.servicelayer.task.repository.TaskGroupRepository
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory implementation of TaskGroupRepository.
 * Suitable for testing and development.
 */
class TaskGroupRepositoryImpl : TaskGroupRepository {

    private val groups = ConcurrentHashMap<String, TaskGroup>()

    init {
        // Initialize with some default groups for demo purposes
        groups["work"] = TaskGroup(id = "work", name = "Work", description = "Work-related tasks")
        groups["personal"] = TaskGroup(id = "personal", name = "Personal", description = "Personal tasks")
        groups["shopping"] = TaskGroup(id = "shopping", name = "Shopping", description = "Shopping tasks")
    }

    override fun findById(id: String): TaskGroup? {
        return groups[id]
    }

    override fun save(group: TaskGroup): TaskGroup {
        groups[group.id] = group
        return group
    }

    override fun existsById(id: String): Boolean {
        return groups.containsKey(id)
    }

    override fun findAll(): List<TaskGroup> {
        return groups.values.toList()
    }
}

