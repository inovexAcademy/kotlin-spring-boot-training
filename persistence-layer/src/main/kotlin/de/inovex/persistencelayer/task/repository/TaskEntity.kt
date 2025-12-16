package de.inovex.persistencelayer.task.repository

import de.inovex.persistencelayer.task.TaskSeverity
import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * JPA Entity representing a Task in the database.
 * This is the persistence layer representation.
 * Uses mutable properties for JPA compatibility.
 */
@Entity
@Table(name = "tasks")
class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L

    @Column(nullable = false)
    lateinit var name: String

    @Column(length = 1000)
    var description: String? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    lateinit var severity: TaskSeverity

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "task_tags", joinColumns = [JoinColumn(name = "task_id")])
    @Column(name = "tag")
    var tags: MutableSet<String> = mutableSetOf()

    @Column(name = "group_id")
    var groupId: String? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: TaskStatus = TaskStatus.TODO

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()

    /**
     * Updates the updatedAt timestamp before persisting.
     */
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }

    /**
     * Sets createdAt timestamp before persisting for the first time.
     */
    @PrePersist
    fun onPersist() {
        val now = LocalDateTime.now()
        createdAt = now
        updatedAt = now
    }

    companion object {
        fun create(
            name: String,
            description: String?,
            severity: TaskSeverity,
            tags: Set<String>,
            groupId: String?
        ): TaskEntity {
            return TaskEntity().apply {
                this.name = name
                this.description = description
                this.severity = severity
                this.tags = tags.toMutableSet()
                this.groupId = groupId
                this.status = TaskStatus.TODO
            }
        }
    }
}

