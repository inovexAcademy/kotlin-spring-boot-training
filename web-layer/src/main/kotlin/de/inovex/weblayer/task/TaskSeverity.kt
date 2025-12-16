package de.inovex.weblayer.task

import kotlinx.serialization.Serializable

@Serializable
enum class TaskSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}