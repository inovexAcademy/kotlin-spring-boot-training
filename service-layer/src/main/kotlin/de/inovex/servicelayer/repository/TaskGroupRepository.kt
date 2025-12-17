package de.inovex.servicelayer.repository

import de.inovex.servicelayer.domain.model.TaskGroup
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

/**
 * Reactive repository for TaskGroup entities.
 * 
 * Demonstrates Spring Data R2DBC with Kotlin coroutines.
 */
@Repository
interface TaskGroupRepository : CoroutineCrudRepository<TaskGroup, Long> {

    /**
     * Find all groups ordered by name.
     */
    fun findAllByOrderByNameAsc(): Flow<TaskGroup>

    /**
     * Find a group by name.
     */
    suspend fun findByName(name: String): TaskGroup?

    /**
     * Check if a group with the given name exists.
     */
    suspend fun existsByName(name: String): Boolean
}

