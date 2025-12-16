package de.inovex.servicelayer.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * TaskGroup domain entity.
 * Groups related tasks together.
 */
@Table("task_groups")
data class TaskGroup(
    @Id
    val id: Long? = null,
    val name: String,
    val description: String? = null,
    val color: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    fun withUpdatedTimestamp(): TaskGroup = copy(updatedAt = Instant.now())
}

