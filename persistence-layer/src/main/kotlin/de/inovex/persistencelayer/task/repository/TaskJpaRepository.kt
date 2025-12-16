package de.inovex.persistencelayer.task.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Spring Data JPA repository for TaskEntity.
 * Provides standard CRUD operations and custom queries.
 */
@Repository
interface TaskJpaRepository : JpaRepository<TaskEntity, Long> {

    /**
     * Finds all tasks, optionally filtered by groupId.
     * Results are sorted by createdAt descending (newest first).
     */
    @Query("SELECT t FROM TaskEntity t WHERE (:groupId IS NULL OR t.groupId = :groupId) ORDER BY t.createdAt DESC")
    fun findAllByGroupId(@Param("groupId") groupId: String?): List<TaskEntity>

    /**
     * Counts tasks, optionally filtered by groupId.
     */
    @Query("SELECT COUNT(t) FROM TaskEntity t WHERE (:groupId IS NULL OR t.groupId = :groupId)")
    fun countByGroupId(@Param("groupId") groupId: String?): Long

    /**
     * Checks if a task exists with the given groupId.
     */
    fun existsByGroupId(groupId: String): Boolean
}

