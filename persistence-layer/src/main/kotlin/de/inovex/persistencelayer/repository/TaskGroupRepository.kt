package de.inovex.persistencelayer.repository

import de.inovex.persistencelayer.entity.TaskGroupEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

/**
 * Reactive repository for TaskGroupEntity using R2DBC.
 * 
 * Demonstrates Spring Data R2DBC with Kotlin coroutines.
 */
@Repository
interface TaskGroupRepository : CoroutineCrudRepository<TaskGroupEntity, Long> {

    /**
     * Find all groups ordered by name.
     */
    fun findAllByOrderByNameAsc(): Flow<TaskGroupEntity>

    /**
     * Find a group by name.
     */
    suspend fun findByName(name: String): TaskGroupEntity?

    /**
     * Check if a group with the given name exists.
     */
    suspend fun existsByName(name: String): Boolean
}
