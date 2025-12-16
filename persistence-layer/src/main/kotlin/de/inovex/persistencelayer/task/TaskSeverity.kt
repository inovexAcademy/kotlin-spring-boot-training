package de.inovex.persistencelayer.task

import kotlinx.serialization.Serializable

@Serializable
enum class TaskSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}

