package de.inovex.persistencelayer.dto

import de.inovex.persistencelayer.config.serialization.InstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * EXERCISE 3.5: Entity Relationships with JOINs
 * 
 * This DTO represents a task with its group information loaded in a single query.
 * Instead of making two queries (one for task, one for group), we use a SQL JOIN.
 * 
 * This pattern is called "projection" - we project specific columns into a custom DTO.
 */

/**
 * DTO for task with group information from a JOIN query.
 * 
 * Used by TaskRepository.findTaskWithGroup() which uses a LEFT JOIN
 * to fetch task and group data in one query.
 */
@Serializable
data class TaskWithGroupDto(
    val id: Long,
    val title: String,
    val description: String?,
    val priority: String,
    val status: String,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val dueDate: Instant?,
    // Group fields from JOIN
    val groupId: Long?,
    val groupName: String?,
    val groupColor: String?
)

/**
 * EXERCISE 3.5a: Task Summary DTO
 * 
 * TODO: Create a data class for a task summary that includes:
 * - id: Long
 * - title: String
 * - priority: String
 * - status: String
 * - groupName: String? (from JOIN)
 * - isOverdue: Boolean (computed from due_date)
 * 
 * This will be used by a repository method that does aggregation.
 */
// TODO: Implement TaskSummaryDto

/**
 * EXERCISE 3.5b: Group Statistics DTO
 * 
 * TODO: Create a data class for group statistics:
 * - groupId: Long
 * - groupName: String
 * - totalTasks: Int
 * - completedTasks: Int
 * - overdueTasks: Int
 * 
 * This will be populated by an aggregation query.
 */
// TODO: Implement GroupStatisticsDto

