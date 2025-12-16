package de.inovex.persistencelayer.task.repository

import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * JPA-based implementation of TaskRepository.
 * Uses Spring Data JPA for database persistence.
 * Follows Kotlin best practices with proper null safety and extension functions.
 */
@Component
class TaskRepositoryImpl(
    private val jpaRepository: TaskJpaRepository
) : TaskRepository {

    override fun save(task: Task): Task {
        val entity = if (task.id == 0L) {
            // New task
            TaskEntity.create(
                name = task.name,
                description = task.description,
                severity = task.severity,
                tags = task.tags,
                groupId = task.groupId
            )
        } else {
            // Update existing task
            jpaRepository.findById(task.id)
                .orElseThrow { IllegalArgumentException("Task with id ${task.id} not found") }
                .apply {
                    name = task.name
                    description = task.description
                    severity = task.severity
                    tags = task.tags.toMutableSet()
                    groupId = task.groupId
                    status = task.status
                    updatedAt = LocalDateTime.now()
                }
        }
        val savedEntity = jpaRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findById(id: Long): Task? {
        return jpaRepository.findById(id)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findAll(groupId: String?): List<Task> {
        return jpaRepository.findAllByGroupId(groupId)
            .map { it.toDomain() }
    }

    override fun deleteById(id: Long): Boolean {
        return if (jpaRepository.existsById(id)) {
            jpaRepository.deleteById(id)
            true
        } else {
            false
        }
    }

    override fun existsById(id: Long): Boolean {
        return jpaRepository.existsById(id)
    }

    override fun count(groupId: String?): Long {
        return jpaRepository.countByGroupId(groupId)
    }
}

/**
 * Extension function to convert TaskEntity to domain Task.
 */
private fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        name = name,
        description = description,
        severity = severity,
        tags = tags.toSet(),
        groupId = groupId,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

