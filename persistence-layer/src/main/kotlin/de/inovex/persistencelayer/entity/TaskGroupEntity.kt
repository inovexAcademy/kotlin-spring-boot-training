package de.inovex.persistencelayer.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * R2DBC Entity for TaskGroup.
 * 
 * Demonstrates:
 * - Spring Data R2DBC with Kotlin data classes
 * - Immutable design - use copy() for updates
 */
@Table("task_groups")
data class TaskGroupEntity(
    @Id
    val id: Long? = null,

    val name: String,

    val description: String? = null,

    val color: String? = null,

    @Column("created_at")
    val createdAt: Instant = Instant.now(),

    @Column("updated_at")
    val updatedAt: Instant = Instant.now()
) {
    fun withUpdatedTimestamp(): TaskGroupEntity = copy(updatedAt = Instant.now())
}
